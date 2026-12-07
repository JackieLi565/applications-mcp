package ca.jackielhx.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ca.jackielhx.model.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByName(String name);

    /**
     * Find or create a new company by name
     */
    default Company findOrCreate(String name) {
        return this.findByName(name).orElseGet(() -> {
            return this.save(new Company(name));
        });
    }
}
