package ca.jackielhx.tool;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.JobApplication.ApplicationStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TrackedJobApplicationsResponse {

    int tracked;

    Map<ApplicationStatus, Long> statusCounts;

    String message;

    public static TrackedJobApplicationsResponse from(List<JobApplication> applications) {
        Map<ApplicationStatus, Long> statusCounts = applications.stream()
                .collect(Collectors.groupingBy(JobApplication::getStatus,
                        () -> new EnumMap<>(ApplicationStatus.class), Collectors.counting()));

        return TrackedJobApplicationsResponse.builder()
                .tracked(applications.size())
                .statusCounts(statusCounts)
                .message(String.format(
                        "Tracked %d job applications. Call list_applications to review the inserted applications and their IDs, then use update_application_details or close_application to correct or close any of them.",
                        applications.size()))
                .build();
    }
}
