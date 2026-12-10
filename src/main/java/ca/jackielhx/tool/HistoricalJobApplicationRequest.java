package ca.jackielhx.tool;

import java.time.LocalDate;
import java.util.List;

import org.springframework.ai.mcp.annotation.McpToolParam;

import ca.jackielhx.model.JobApplication.ApplicationStatus;

public record HistoricalJobApplicationRequest(
        @McpToolParam(description = "Company name") String company,
        @McpToolParam(description = "Position title") String position,
        @McpToolParam(description = "Current status of the application") ApplicationStatus status,
        @McpToolParam(description = "Date the application was submitted (ISO-8601, e.g. 2026-12-04)") LocalDate submittedDate,
        @McpToolParam(description = "Date the application was closed (ISO-8601, e.g. 2026-12-04). Required when status is CLOSED, must be omitted otherwise.", required = false) LocalDate closedDate,
        @McpToolParam(description = "Resume version used for this application", required = false) String resumeVersion,
        @McpToolParam(description = "Job posting URL", required = false) String url,
        @McpToolParam(description = "Unique location names for the position", required = false) List<String> locations) {
}
