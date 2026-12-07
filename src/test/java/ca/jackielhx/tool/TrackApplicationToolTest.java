package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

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
    void addJobApplicationAppliesDefaults() {
        JobApplicationResponse response = tool.addJobApplication("Acme", "Engineer", null, null, null, null);

        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(response.getSubmittedDate()).isEqualTo(LocalDate.now());
        assertThat(response.getClosedDate()).isNull();
    }

    @Test
    void addJobApplicationKeepsExplicitSubmittedDate() {
        LocalDate submitted = LocalDate.of(2026, 3, 15);

        JobApplicationResponse response = tool.addJobApplication("Acme", "Engineer", submitted, null, null, null);

        assertThat(response.getSubmittedDate()).isEqualTo(submitted);
    }

    @Test
    void addJobApplicationStripsCompanyToReuseExistingCompany() {
        Company existing = companies.save(new Company("Acme"));

        JobApplicationResponse response = tool.addJobApplication("  Acme  ", "Engineer", null, null, null, null);

        JobApplication application = jobApplications.findById(response.getId()).orElseThrow();
        assertThat(application.getCompany().getId()).isEqualTo(existing.getId());
        assertThat(companies.count()).isEqualTo(1);
    }

    @Test
    void addJobApplicationStripsLocationsToReuseExistingLocation() {
        Location existing = locations.save(new Location("Toronto"));

        JobApplicationResponse response = tool.addJobApplication("Acme", "Engineer", null, null, null,
                List.of("  Toronto  "));

        JobApplication application = jobApplications.findById(response.getId()).orElseThrow();
        assertThat(application.getLocations()).extracting(Location::getId).containsExactly(existing.getId());
        assertThat(locations.count()).isEqualTo(1);
    }
}
