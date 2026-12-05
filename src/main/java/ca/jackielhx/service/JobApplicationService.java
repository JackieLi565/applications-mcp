package ca.jackielhx.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.Company;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.model.Location;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@Service
@Validated
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplications;
    private final CompanyRepository companies;
    private final LocationRepository locations;

    @McpTool(name = "list_applications", description = "List all tracked job applications, most recently submitted first.", annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional(readOnly = true)
    public List<JobApplicationSummary> listApplications() {
        return jobApplications.findAll(Sort.by(Sort.Direction.DESC, "submittedDate")).stream()
                .map(JobApplicationSummary::from)
                .toList();
    }

    @McpTool(name = "track_application", description = "Track a new job application. New company and location names are created automatically.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false))
    @Transactional
    public JobApplicationSummary addApplication(
            @McpToolParam(description = "Company name") @NotBlank String company,
            @McpToolParam(description = "Position title") @NotBlank String position,
            @McpToolParam(description = "Date the application was submitted (ISO-8601, e.g. 2026-12-04). Defaults to today.", required = false) LocalDate submittedDate,
            @McpToolParam(description = "Resume version used for this application", required = false) String resumeVersion,
            @McpToolParam(description = "Job posting URL", required = false) String url,
            @McpToolParam(description = "Location names for the position", required = false) List<@NotBlank String> locations) {
        JobApplication application = new JobApplication();
        application.setCompany(findOrCreateCompany(company));
        application.setPosition(position.strip());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setSubmittedDate(submittedDate == null ? LocalDate.now() : submittedDate);
        application.setResumeVersion(resumeVersion);
        application.setUrl(url);
        if (locations != null)
            application.setLocations(resolveLocations(locations));

        return JobApplicationSummary.from(jobApplications.saveAndFlush(application));
    }

    @McpTool(name = "update_application_details", description = "Update the details of an existing job application by ID. Only provided fields are changed; status and closed date remain unchanged.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional
    public JobApplicationSummary updateApplicationDetails(
            @McpToolParam(description = "ID of the job application to update") @NotNull Long id,
            @McpToolParam(description = "New company name", required = false) String company,
            @McpToolParam(description = "New position title", required = false) String position,
            @McpToolParam(description = "New application status", required = false) ApplicationStatus status,
            @McpToolParam(description = "New submitted date (ISO-8601, e.g. 2026-12-04)", required = false) LocalDate submittedDate,
            @McpToolParam(description = "New resume version", required = false) String resumeVersion,
            @McpToolParam(description = "New job posting URL", required = false) String url,
            @McpToolParam(description = "Replacement set of location names", required = false) List<@NotBlank String> locations) {
        JobApplication application = findApplication(id);
        if (company != null)
            application.setCompany(findOrCreateCompany(company));
        if (position != null)
            application.setPosition(position.strip());
        if (submittedDate != null)
            application.setSubmittedDate(submittedDate);
        if (resumeVersion != null)
            application.setResumeVersion(resumeVersion);
        if (url != null)
            application.setUrl(url);
        if (locations != null)
            application.setLocations(resolveLocations(locations));
        if (status != null) {
            if (status == ApplicationStatus.CLOSED)
                throw new ApplicationException(
                        "update_application_details cannot close an application; use close_application instead");
            application.reopenApplication(status);
        }
        return JobApplicationSummary.from(jobApplications.saveAndFlush(application));
    }

    @McpTool(name = "close_application", description = "Closes the status of an existing job application by ID.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional
    public JobApplicationSummary closeApplication(
            @McpToolParam(description = "ID of the job application to update") @NotNull Long id,
            @McpToolParam(description = "Date the application was closed (ISO-8601, e.g. 2026-12-04). Defaults to today.", required = false) LocalDate closedDate) {
        JobApplication application = findApplication(id);
        application.closeApplication(closedDate == null ? LocalDate.now() : closedDate);
        return JobApplicationSummary.from(jobApplications.saveAndFlush(application));
    }

    @McpTool(name = "remove_application", description = "Permanently removes a job application by ID. Returns the removed application.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false, openWorldHint = false))
    @Transactional
    public JobApplicationSummary removeApplication(
            @McpToolParam(description = "ID of the job application to remove") @NotNull Long id) {
        JobApplication application = findApplication(id);
        JobApplicationSummary summary = JobApplicationSummary.from(application);
        jobApplications.delete(application);
        return summary;
    }

    // service helpers
    private JobApplication findApplication(Long id) {
        return jobApplications.findById(id)
                .orElseThrow(() -> new ApplicationException("job application " + id + " not found"));
    }

    private Set<Location> resolveLocations(List<String> names) {
        return names.stream()
                .map(l -> findOrCreateLocation(l))
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Location findOrCreateLocation(String name) {
        String trimmed = name.strip();
        return locations.findByName(trimmed).orElseGet(() -> {
            Location location = new Location(trimmed);
            return locations.save(location);
        });
    }

    private Company findOrCreateCompany(String name) {
        String trimmed = name.strip();
        return companies.findByName(trimmed).orElseGet(() -> {
            Company company = new Company(trimmed);
            return companies.save(company);
        });
    }
}
