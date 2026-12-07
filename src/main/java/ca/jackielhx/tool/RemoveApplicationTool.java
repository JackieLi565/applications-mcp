package ca.jackielhx.tool;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.ApplicationException;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RemoveApplicationTool {
    private final JobApplicationRepository jobApplicationsRepo;

    @McpTool(name = "remove_application", description = "Permanently removes a job application by ID. Returns the removed application.", annotations = @McpAnnotations(readOnlyHint = false, destructiveHint = true, idempotentHint = false, openWorldHint = false))
    @Transactional
    public JobApplicationResponse removeApplication(
            @McpToolParam(description = "ID of the job application to remove") Long id) {
        JobApplication application = jobApplicationsRepo.findById(id)
                .orElseThrow(() -> new ApplicationException("job application " + id + " not found"));

        JobApplicationResponse summary = JobApplicationResponse.from(application);
        jobApplicationsRepo.delete(application);

        return summary;
    }
}
