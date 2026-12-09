package ca.jackielhx.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.JobApplication.ApplicationStatus;

class JobApplicationTest {

    private static final LocalDate CLOSED_DATE = LocalDate.of(2026, 11, 1);

    @Test
    void closeApplicationSetsClosedStatusAndDate() {
        JobApplication application = new JobApplication();
        application.setStatus(ApplicationStatus.APPLIED);

        application.closeApplication(CLOSED_DATE);

        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.CLOSED);
        assertThat(application.getClosedDate()).isEqualTo(CLOSED_DATE);
    }

    @ParameterizedTest
    @EnumSource(names = { "APPLIED", "PENDING" })
    void reopenApplicationSetsStatusAndClearsClosedDate(ApplicationStatus status) {
        JobApplication application = new JobApplication();
        application.closeApplication(CLOSED_DATE);

        application.reopenApplication(status);

        assertThat(application.getStatus()).isEqualTo(status);
        assertThat(application.getClosedDate()).isNull();
    }

    @Test
    void reopenApplicationRejectsClosedStatus() {
        JobApplication application = new JobApplication();
        application.closeApplication(CLOSED_DATE);

        assertThatThrownBy(() -> application.reopenApplication(ApplicationStatus.CLOSED))
                .isInstanceOf(ApplicationException.class);
        assertThat(application.getClosedDate()).isEqualTo(CLOSED_DATE);
    }

    @ParameterizedTest
    @EnumSource(names = { "APPLIED", "PENDING" })
    void validateClosedDateRejectsOpenStatusWithClosedDate(ApplicationStatus status) {
        JobApplication application = new JobApplication();
        application.setCompany(new Company("Acme Corp"));
        application.setPosition("Software Engineer");
        application.setStatus(status);
        application.setClosedDate(CLOSED_DATE);

        assertThatThrownBy(application::validateClosedDate)
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Acme Corp")
                .hasMessageContaining("Software Engineer")
                .hasMessageContaining(status.name())
                .hasMessageContaining(CLOSED_DATE.toString());
    }

    @Test
    void validateClosedDateRejectsClosedStatusWithoutClosedDate() {
        JobApplication application = new JobApplication();
        application.setCompany(new Company("Acme Corp"));
        application.setPosition("Software Engineer");
        application.setStatus(ApplicationStatus.CLOSED);
        application.setClosedDate(null);

        assertThatThrownBy(application::validateClosedDate)
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("Acme Corp")
                .hasMessageContaining("Software Engineer")
                .hasMessageContaining(ApplicationStatus.CLOSED.name())
                .hasMessageContaining("null");
    }
}
