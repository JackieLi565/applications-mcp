package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.repository.JobApplicationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RemoveApplicationToolTest {

    private static final long UNKNOWN_ID = 999_999L;

    @Autowired
    private RemoveApplicationTool tool;

    @Autowired
    private TrackApplicationTool trackTool;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Test
    void removeApplicationRejectsUnknownId() {
        assertThatThrownBy(() -> tool.removeApplication(UNKNOWN_ID))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void removeApplicationReturnsRemovedApplication() {
        JobApplicationResponse tracked = trackTool.addJobApplication("Acme", "Engineer", LocalDate.of(2026, 3, 15),
                "v1", "https://acme.example/jobs/1", List.of("Toronto", "Remote"));

        JobApplicationResponse removed = tool.removeApplication(tracked.getId());

        assertThat(removed).isEqualTo(tracked);
        assertThat(jobApplications.findById(tracked.getId())).isEmpty();
    }
}
