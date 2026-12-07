package ca.jackielhx.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ca.jackielhx.model.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByName(String name);

    /**
     * Find or create a new location by name
     */
    default Location findOrCreate(String name) {
        return this.findByName(name).orElseGet(() -> {
            return this.save(new Location(name));
        });
    }
}
