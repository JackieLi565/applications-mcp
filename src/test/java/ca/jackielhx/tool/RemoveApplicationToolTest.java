package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RemoveApplicationToolTest {

    private static final long UNKNOWN_ID = 999_999L;

    @Autowired
    private RemoveApplicationTool tool;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private LocationRepository locations;

    @Test
    void removeApplicationRejectsUnknownId() {
        assertThatThrownBy(() -> tool.removeApplication(UNKNOWN_ID))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void removeApplicationReturnsRemovedApplication() {
        JobApplication application = new JobApplication();
        application.setCompany(companies.findOrCreate("Acme"));
        application.setPosition("Engineer");
        application.setStatus(ApplicationStatus.APPLIED);
        application.setSubmittedDate(LocalDate.of(2026, 3, 15));
        application.setResumeVersion("v1");
        application.setUrl("https://acme.example/jobs/1");
        application.setLocations(new HashSet<>(Set.of(locations.findOrCreate("Toronto"),
                locations.findOrCreate("Remote"))));
        JobApplicationResponse tracked = JobApplicationResponse.from(jobApplications.save(application));

        JobApplicationResponse removed = tool.removeApplication(tracked.getId());

        assertThat(removed).isEqualTo(tracked);
        assertThat(jobApplications.findById(tracked.getId())).isEmpty();
    }
}
