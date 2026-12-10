package ca.jackielhx.tool;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.model.Location;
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

    @McpTool(name = "track_applications", description = "Track multiple new job applications in one request. Each application starts as APPLIED and its submitted date defaults to today. New company and location names are created automatically. If any application is invalid, none are tracked.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false))
    @Transactional
    public TrackedJobApplicationsResponse trackJobApplications(
            @McpToolParam(description = "New job applications to track") List<JobApplicationRequest> applications) {
        List<JobApplication> tracked = applications.stream().map(request -> {
            JobApplication application = new JobApplication();

            application.setCompany(companiesRepo.findOrCreate(request.company().strip()));
            application.setPosition(request.position().strip());
            application.setResumeVersion(request.resumeVersion());
            application.setUrl(request.url());
            application.setStatus(ApplicationStatus.APPLIED);
            application.setSubmittedDate(request.submittedDate() == null ? LocalDate.now() : request.submittedDate());

            if (request.locations() != null)
                application.setLocations(mapLocations(request.locations()));
            return application;
        }).toList();

        return TrackedJobApplicationsResponse.from(jobApplicationsRepo.saveAllAndFlush(tracked));
    }

    @McpTool(name = "track_historical_applications", description = "Track multiple past job applications in one request. Status and submitted date are required for every application and have no defaults; CLOSED applications also require a closed date. New company and location names are created automatically. If any application is invalid, none are tracked.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = false, idempotentHint = false, openWorldHint = false))
    @Transactional
    public TrackedJobApplicationsResponse trackHistoricalJobApplications(
            @McpToolParam(description = "Historical job applications to track") List<HistoricalJobApplicationRequest> applications) {
        List<JobApplication> tracked = applications.stream().map(request -> {
            JobApplication application = new JobApplication();

            application.setCompany(companiesRepo.findOrCreate(request.company().strip()));
            application.setPosition(request.position().strip());
            application.setResumeVersion(request.resumeVersion());
            application.setUrl(request.url());
            application.setStatus(request.status());
            application.setSubmittedDate(request.submittedDate());
            application.setClosedDate(request.closedDate());

            if (request.locations() != null)
                application.setLocations(mapLocations(request.locations()));

            return application;
        }).toList();

        return TrackedJobApplicationsResponse.from(jobApplicationsRepo.saveAllAndFlush(tracked));
    }

    private Set<Location> mapLocations(List<String> locations) {
        return locations.stream().map(location -> locationsRepo.findOrCreate(location.strip()))
                .collect(Collectors.toCollection(HashSet::new));
    }
}
