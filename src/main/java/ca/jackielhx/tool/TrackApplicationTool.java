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

import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.repository.CompanyRepository;
import ca.jackielhx.repository.JobApplicationRepository;
import ca.jackielhx.repository.LocationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrackApplicationTool {
    private final JobApplicationRepository jobApplicationsRepo;
    private final CompanyRepository companiesRepo;
    private final LocationRepository locationsRepo;

    @McpTool(name = "track_application", description = "Track a new job application. New company and location names are created automatically.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false))
    @Transactional
    public JobApplicationResponse addJobApplication(
            @McpToolParam(description = "Company name") String company,
            @McpToolParam(description = "Position title") String position,
            @McpToolParam(description = "Date the application was submitted (ISO-8601, e.g. 2026-12-04). Defaults to today.", required = false) LocalDate submittedDate,
            @McpToolParam(description = "Resume version used for this application", required = false) String resumeVersion,
            @McpToolParam(description = "Job posting URL", required = false) String url,
            @McpToolParam(description = "Unique location names for the position", required = false) List<String> locations) {
        JobApplication application = new JobApplication();

        application.setCompany(companiesRepo.findOrCreate(company.strip()));
        application.setPosition(position.strip());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setSubmittedDate(submittedDate == null ? LocalDate.now() : submittedDate);
        application.setResumeVersion(resumeVersion);
        application.setUrl(url);

        if (locations != null)
            application.setLocations(
                    locations.stream().map(location -> locationsRepo.findOrCreate(location.strip()))
                            .collect(Collectors.toCollection(HashSet::new)));

        return JobApplicationResponse.from(jobApplicationsRepo.saveAndFlush(application));
    }
}
