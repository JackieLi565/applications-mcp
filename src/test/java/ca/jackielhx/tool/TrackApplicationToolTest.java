package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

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
class TrackApplicationToolTest {

    @Autowired
    private TrackApplicationTool tool;

    @Autowired
    private JobApplicationRepository jobApplications;

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private LocationRepository locations;

    @Test
    void trackJobApplicationsStripsCompanyToReuseExistingCompany() {
        Company existing = companies.save(new Company("Acme"));

        tool.trackJobApplications(List.of(new JobApplicationRequest("  Acme  ", "Engineer", null, null, null, null)));

        JobApplication application = jobApplications.findAll().get(0);
        assertThat(application.getCompany().getId()).isEqualTo(existing.getId());
        assertThat(companies.count()).isEqualTo(1);
    }

    @Test
    void trackJobApplicationsStripsLocationsToReuseExistingLocation() {
        Location existing = locations.save(new Location("Toronto"));

        tool.trackJobApplications(List.of(
                new JobApplicationRequest("Acme", "Engineer", null, null, null, List.of("  Toronto  "))));

        JobApplication application = jobApplications.findAll().get(0);
        assertThat(application.getLocations()).extracting(Location::getId).containsExactly(existing.getId());
        assertThat(locations.count()).isEqualTo(1);
    }

    @Test
    void trackJobApplicationsTracksAllAsApplied() {
        TrackedJobApplicationsResponse response = tool.trackJobApplications(List.of(
                new JobApplicationRequest("Acme", "Engineer", null, null, null, List.of("Toronto")),
                new JobApplicationRequest("Globex", "Developer", LocalDate.of(2026, 3, 15), "v2", null, null)));

        assertThat(response.getTracked()).isEqualTo(2);
        assertThat(response.getStatusCounts()).containsExactlyEntriesOf(Map.of(ApplicationStatus.APPLIED, 2L));
        assertThat(response.getMessage()).contains("list_applications");
        assertThat(jobApplications.count()).isEqualTo(2);
    }

    @Test
    void trackJobApplicationsDefaultsSubmittedDateToToday() {
        LocalDate before = LocalDate.now();

        tool.trackJobApplications(List.of(new JobApplicationRequest("Acme", "Engineer", null, null, null, null)));

        LocalDate after = LocalDate.now();
        JobApplication application = jobApplications.findAll().get(0);
        assertThat(application.getSubmittedDate()).isBetween(before, after);
    }

    @Test
    void trackHistoricalJobApplicationsStripsCompanyToReuseExistingCompany() {
        Company existing = companies.save(new Company("Acme"));

        tool.trackHistoricalJobApplications(List.of(new HistoricalJobApplicationRequest("  Acme  ", "Engineer",
                ApplicationStatus.PENDING, LocalDate.of(2026, 3, 15), null, null, null, null)));

        JobApplication application = jobApplications.findAll().get(0);
        assertThat(application.getCompany().getId()).isEqualTo(existing.getId());
        assertThat(companies.count()).isEqualTo(1);
    }

    @Test
    void trackHistoricalJobApplicationsStripsLocationsToReuseExistingLocation() {
        Location existing = locations.save(new Location("Toronto"));

        tool.trackHistoricalJobApplications(List.of(new HistoricalJobApplicationRequest("Acme", "Engineer",
                ApplicationStatus.PENDING, LocalDate.of(2026, 3, 15), null, null, null, List.of("  Toronto  "))));

        JobApplication application = jobApplications.findAll().get(0);
        assertThat(application.getLocations()).extracting(Location::getId).containsExactly(existing.getId());
        assertThat(locations.count()).isEqualTo(1);
    }
}
