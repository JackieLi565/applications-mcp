package ca.jackielhx.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JobApplicationServiceTest {

    private static final long UNKNOWN_ID = 999_999L;

    @Autowired
    private JobApplicationService service;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private LocationRepository locations;

    @Test
    void addApplicationAppliesDefaults() {
        JobApplicationSummary summary = service.addApplication("Acme", "Engineer", null, null, null, null);

        assertThat(summary.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(summary.getSubmittedDate()).isEqualTo(LocalDate.now());
        assertThat(summary.getClosedDate()).isNull();
        assertThat(summary.getLocations()).isEmpty();
    }

    @Test
    void addApplicationKeepsExplicitSubmittedDate() {
        LocalDate submitted = LocalDate.of(2026, 3, 15);

        JobApplicationSummary summary = service.addApplication("Acme", "Engineer", submitted, null, null, null);

        assertThat(summary.getSubmittedDate()).isEqualTo(submitted);
    }

    @Test
    void addApplicationCreatesUnknownCompanyAndLocations() {
        JobApplicationSummary summary = service.addApplication("Acme", "Engineer", null, null, null,
                List.of("Toronto", "Remote"));

        assertThat(summary.getCompany()).isEqualTo("Acme");
        assertThat(summary.getLocations()).containsExactly("Remote", "Toronto");
        assertThat(companies.count()).isEqualTo(1);
        assertThat(locations.count()).isEqualTo(2);
    }

    @Test
    void addApplicationReusesExistingCompanyAndLocationsIgnoringCaseAndWhitespace() {
        service.addApplication("Acme", "Engineer", null, null, null, List.of("Toronto"));

        JobApplicationSummary summary = service.addApplication(" acme ", "Designer", null, null, null,
                List.of(" toronto "));

        assertThat(summary.getCompany()).isEqualTo("Acme");
        assertThat(summary.getLocations()).containsExactly("Toronto");
        assertThat(companies.count()).isEqualTo(1);
        assertThat(locations.count()).isEqualTo(1);
    }

    @Test
    void addApplicationCollapsesDuplicateLocationsInOneInput() {
        JobApplicationSummary summary = service.addApplication("Acme", "Engineer", null, null, null,
                List.of("Toronto", "toronto"));

        assertThat(summary.getLocations()).containsExactly("Toronto");
        assertThat(locations.count()).isEqualTo(1);
    }

    @Test
    void updateApplicationDetailsChangesOnlyProvidedFields() {
        LocalDate submitted = LocalDate.of(2026, 1, 15);
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", submitted, "v1",
                "https://acme.example/jobs/1", List.of("Toronto"));

        JobApplicationSummary updated = service.updateApplicationDetails(original.getId(), null, "Senior Engineer",
                null, null, null, null, null);

        assertThat(updated.getPosition()).isEqualTo("Senior Engineer");
        assertThat(updated.getCompany()).isEqualTo("Acme");
        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(updated.getSubmittedDate()).isEqualTo(submitted);
        assertThat(updated.getClosedDate()).isNull();
        assertThat(updated.getResumeVersion()).isEqualTo("v1");
        assertThat(updated.getUrl()).isEqualTo("https://acme.example/jobs/1");
        assertThat(updated.getLocations()).containsExactly("Toronto");
    }

    @Test
    void updateApplicationDetailsRedirectsClosedStatusToCloseApplication() {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null, null);

        assertThatThrownBy(() -> service.updateApplicationDetails(original.getId(), null, null,
                ApplicationStatus.CLOSED, null, null, null, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("close_application");

        // Verify that the application was not closed
        assertThat(jobApplications.findById(original.getId()))
                .hasValueSatisfying(application -> {
                    assertThat(application.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
                    assertThat(application.getClosedDate()).isNull();
                });
    }

    @Test
    void updateApplicationDetailsWithEmptyLocationsClearsLocations() {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null,
                List.of("Toronto", "Remote"));

        JobApplicationSummary updated = service.updateApplicationDetails(original.getId(), null, null, null, null,
                null, null, List.of());

        assertThat(updated.getLocations()).isEmpty();
    }

    @Test
    void updateApplicationDetailsWithNullLocationsKeepsLocations() {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null,
                List.of("Toronto", "Remote"));

        JobApplicationSummary updated = service.updateApplicationDetails(original.getId(), null, "Senior Engineer",
                null, null, null, null, null);

        assertThat(updated.getLocations()).containsExactly("Remote", "Toronto");
    }

    @ParameterizedTest
    @EnumSource(names = { "APPLIED", "PENDING" })
    void updateApplicationDetailsReopensClosedApplication(ApplicationStatus status) {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null, null);
        service.closeApplication(original.getId(), LocalDate.of(2026, 11, 1));

        JobApplicationSummary updated = service.updateApplicationDetails(original.getId(), null, null, status, null,
                null, null, null);

        assertThat(updated.getStatus()).isEqualTo(status);
        assertThat(updated.getClosedDate()).isNull();
    }

    @Test
    void updateApplicationDetailsReusesExistingCompanyAndLocations() {
        service.addApplication("Acme", "Engineer", null, null, null, List.of("Toronto"));
        JobApplicationSummary other = service.addApplication("Globex", "Engineer", null, null, null, null);

        JobApplicationSummary updated = service.updateApplicationDetails(other.getId(), " acme ", null, null, null,
                null, null, List.of("TORONTO"));

        assertThat(updated.getCompany()).isEqualTo("Acme");
        assertThat(updated.getLocations()).containsExactly("Toronto");
        assertThat(companies.count()).isEqualTo(2);
        assertThat(locations.count()).isEqualTo(1);
    }

    @Test
    void updateApplicationDetailsCreatesUnknownCompanyAndLocations() {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null,
                List.of("Toronto"));

        JobApplicationSummary updated = service.updateApplicationDetails(original.getId(), "Initech", null, null,
                null, null, null, List.of("Remote"));

        assertThat(updated.getCompany()).isEqualTo("Initech");
        assertThat(updated.getLocations()).containsExactly("Remote");
        assertThat(companies.count()).isEqualTo(2);
        assertThat(locations.count()).isEqualTo(2);
    }

    @Test
    void closeApplicationDefaultsToToday() {
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null, null);

        JobApplicationSummary closed = service.closeApplication(original.getId(), null);

        assertThat(closed.getStatus()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(closed.getClosedDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void closeApplicationKeepsExplicitDate() {
        LocalDate closedDate = LocalDate.of(2026, 11, 1);
        JobApplicationSummary original = service.addApplication("Acme", "Engineer", null, null, null, null);

        JobApplicationSummary closed = service.closeApplication(original.getId(), closedDate);

        assertThat(closed.getClosedDate()).isEqualTo(closedDate);
    }

    @Test
    void updateApplicationDetailsRejectsUnknownId() {
        assertThatThrownBy(() -> service.updateApplicationDetails(UNKNOWN_ID, null, "Engineer", null, null, null,
                null, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void closeApplicationRejectsUnknownId() {
        assertThatThrownBy(() -> service.closeApplication(UNKNOWN_ID, null))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void removeApplicationRejectsUnknownId() {
        assertThatThrownBy(() -> service.removeApplication(UNKNOWN_ID))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }
}
