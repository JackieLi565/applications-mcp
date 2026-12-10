package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.Company;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.model.Location;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UpdateApplicationToolTest {

    private static final long UNKNOWN_ID = 999_999L;

    @Autowired
    private UpdateApplicationTool tool;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private LocationRepository locations;

    @Test
    void updateJobApplicationDetailsRejectsUnknownId() {
        assertThatThrownBy(() -> tool.updateJobApplicationDetails(UNKNOWN_ID, null, "Engineer", null, null, null,
                null, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void updateJobApplicationDetailsRedirectsClosedStatusToCloseApplication() {
        JobApplication original = saveApplication("Acme");

        assertThatThrownBy(() -> tool.updateJobApplicationDetails(original.getId(), null, null,
                ApplicationStatus.CLOSED, null, null, null, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("close_application");

        assertThat(jobApplications.findById(original.getId()))
                .hasValueSatisfying(application -> {
                    assertThat(application.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
                    assertThat(application.getClosedDate()).isNull();
                });
    }

    @Test
    void closeJobApplicationRejectsUnknownId() {
        assertThatThrownBy(() -> tool.closeJobApplication(UNKNOWN_ID, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void closeJobApplicationDefaultsToToday() {
        JobApplication original = saveApplication("Acme");

        JobApplicationResponse closed = tool.closeJobApplication(original.getId(), null);

        assertThat(closed.getStatus()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(closed.getClosedDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void closeJobApplicationKeepsExplicitDate() {
        LocalDate closedDate = LocalDate.of(2026, 11, 1);
        JobApplication original = saveApplication("Acme");

        JobApplicationResponse closed = tool.closeJobApplication(original.getId(), closedDate);

        assertThat(closed.getStatus()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(closed.getClosedDate()).isEqualTo(closedDate);
    }

    @Test
    void updateJobApplicationDetailsStripsCompanyToReuseExistingCompany() {
        Company existing = companies.save(new Company("Acme"));
        JobApplication original = saveApplication("Globex");

        tool.updateJobApplicationDetails(original.getId(), "  Acme  ", null, null, null, null, null, null);

        JobApplication application = jobApplications.findById(original.getId()).orElseThrow();
        assertThat(application.getCompany().getId()).isEqualTo(existing.getId());
        assertThat(companies.count()).isEqualTo(2);
    }

    @Test
    void updateJobApplicationDetailsStripsLocationsToReuseExistingLocation() {
        Location existing = locations.save(new Location("Toronto"));
        JobApplication original = saveApplication("Acme", "Waterloo");

        tool.updateJobApplicationDetails(original.getId(), null, null, null, null, null, null,
                List.of("  Toronto  "));

        JobApplication application = jobApplications.findById(original.getId()).orElseThrow();
        assertThat(application.getLocations()).extracting(Location::getId).containsExactly(existing.getId());
        assertThat(locations.count()).isEqualTo(2);
    }

    private JobApplication saveApplication(String company, String... locationNames) {
        JobApplication application = new JobApplication();
        application.setCompany(companies.findOrCreate(company));
        application.setPosition("Engineer");
        application.setStatus(ApplicationStatus.APPLIED);
        application.setSubmittedDate(LocalDate.now());
        application.setLocations(Arrays.stream(locationNames).map(locations::findOrCreate)
                .collect(Collectors.toCollection(HashSet::new)));
        return jobApplications.save(application);
    }
}
