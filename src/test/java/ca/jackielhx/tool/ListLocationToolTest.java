package ca.jackielhx.tool;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.Location;
import ca.jackielhx.repository.LocationRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ListLocationToolTest {

    @Autowired
    private ListLocationTool tool;

    @Autowired
    private LocationRepository locations;

    @Test
    void listLocationsSortsByName() {
        locations.save(new Location("Waterloo"));
        locations.save(new Location("remote"));
        locations.save(new Location("Toronto"));

        assertThat(tool.listLocations()).containsExactly("remote", "Toronto", "Waterloo");
    }
}
