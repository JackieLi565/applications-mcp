package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ListApplicationToolTest {

    @Autowired
    private ListApplicationTool tool;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Autowired
    private CompanyRepository companies;

    @Test
    void listJobApplicationsSortsBySubmittedDateDescending() {
        LocalDate march = LocalDate.of(2026, 3, 1);
        LocalDate november = LocalDate.of(2026, 11, 15);
        LocalDate june = LocalDate.of(2026, 6, 10);
        saveApplication("Acme", march);
        saveApplication("Globex", november);
        saveApplication("Initech", june);

        assertThat(tool.listJobApplications())
                .extracting(JobApplicationResponse::getSubmittedDate)
                .containsExactly(november, june, march);
    }

    private void saveApplication(String company, LocalDate submittedDate) {
        JobApplication application = new JobApplication();
        application.setCompany(companies.findOrCreate(company));
        application.setPosition("Engineer");
        application.setStatus(ApplicationStatus.APPLIED);
        application.setSubmittedDate(submittedDate);
        jobApplications.save(application);
    }
}
