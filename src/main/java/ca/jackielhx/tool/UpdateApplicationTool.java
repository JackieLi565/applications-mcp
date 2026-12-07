package ca.jackielhx.tool;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UpdateApplicationTool {

    private final JobApplicationRepository jobApplicationsRepo;
    private final CompanyRepository companiesRepo;
    private final LocationRepository locationsRepo;

    @McpTool(name = "update_application_details", description = "Update the details of an existing job application by ID. Only provided fields are changed.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional
    public JobApplicationResponse updateJobApplicationDetails(
            @McpToolParam(description = "ID of the job application to update") Long id,
            @McpToolParam(description = "New company name", required = false) String company,
            @McpToolParam(description = "New position title", required = false) String position,
            @McpToolParam(description = "New application status", required = false) ApplicationStatus status,
            @McpToolParam(description = "New submitted date (ISO-8601, e.g. 2026-12-04)", required = false) LocalDate submittedDate,
            @McpToolParam(description = "New resume version", required = false) String resumeVersion,
            @McpToolParam(description = "New job posting URL", required = false) String url,
            @McpToolParam(description = "Replacement set of location names", required = false) List<String> locations) {
        JobApplication application = jobApplicationsRepo.findById(id)
                .orElseThrow(() -> new ApplicationException("job application " + id + " not found"));

        if (company != null)
            application.setCompany(companiesRepo.findOrCreate(company.strip()));
        if (position != null)
            application.setPosition(position.strip());
        if (submittedDate != null)
            application.setSubmittedDate(submittedDate);
        if (resumeVersion != null)
            application.setResumeVersion(resumeVersion);
        if (url != null)
            application.setUrl(url);
        if (locations != null)
            application.setLocations(
                    locations.stream().map(location -> locationsRepo.findOrCreate(location.strip()))
                            .collect(Collectors.toCollection(HashSet::new)));
        if (status != null) {
            if (status == ApplicationStatus.CLOSED)
                throw new ApplicationException(
                        "update_application_details cannot close an application; use close_application instead");
            application.reopenApplication(status);
        }

        return JobApplicationResponse.from(jobApplicationsRepo.saveAndFlush(application));
    }

    @McpTool(name = "close_application", description = "Closes the status of an existing job application by ID.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional
    public JobApplicationResponse closeJobApplication(
            @McpToolParam(description = "ID of the job application to update") Long id,
            @McpToolParam(description = "Date the application was closed (ISO-8601, e.g. 2026-12-04). Defaults to today.", required = false) LocalDate closedDate) {
        JobApplication application = jobApplicationsRepo.findById(id)
                .orElseThrow(() -> new ApplicationException("job application " + id + " not found"));

        application.closeApplication(closedDate == null ? LocalDate.now() : closedDate);

        return JobApplicationResponse.from(jobApplicationsRepo.saveAndFlush(application));
    }
}
