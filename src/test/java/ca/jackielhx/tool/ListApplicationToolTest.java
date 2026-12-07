package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ListApplicationToolTest {

    @Autowired
    private ListApplicationTool tool;

    @Autowired
    private TrackApplicationTool trackTool;

    @Test
    void listJobApplicationsSortsBySubmittedDateDescending() {
        LocalDate march = LocalDate.of(2026, 3, 1);
        LocalDate november = LocalDate.of(2026, 11, 15);
        LocalDate june = LocalDate.of(2026, 6, 10);
        trackTool.addJobApplication("Acme", "Engineer", march, null, null, null);
        trackTool.addJobApplication("Globex", "Engineer", november, null, null, null);
        trackTool.addJobApplication("Initech", "Engineer", june, null, null, null);

        assertThat(tool.listJobApplications())
                .extracting(JobApplicationResponse::getSubmittedDate)
                .containsExactly(november, june, march);
    }
}
