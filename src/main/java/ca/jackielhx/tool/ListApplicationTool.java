package ca.jackielhx.tool;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.jackielhx.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ListApplicationTool {
    private final JobApplicationRepository jobApplications;

    @McpTool(name = "list_applications", description = "List all tracked job applications, most recently submitted first.", annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, idempotentHint = true, openWorldHint = false))
    @Transactional(readOnly = true)
    public List<JobApplicationResponse> listJobApplications() {
        return jobApplications.findAll(Sort.by(Sort.Direction.DESC, "submittedDate")).stream()
                .map(JobApplicationResponse::from)
                .toList();
    }
}
