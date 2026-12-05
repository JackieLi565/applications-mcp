package ca.jackielhx.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ca.jackielhx.model.JobApplication;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Override
    @EntityGraph(attributePaths = { "company", "locations" })
    List<JobApplication> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = { "company", "locations" })
    Optional<JobApplication> findById(Long id);
}
