package ca.jackielhx.tool;

import java.time.LocalDate;
import java.util.List;

import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.Location;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class JobApplicationResponse {

    Long id;

    String company;

    String position;

    ApplicationStatus status;

    LocalDate submittedDate;

    LocalDate closedDate;

    String resumeVersion;

    String url;

    List<String> locations;

    public static JobApplicationResponse from(JobApplication application) {
        return JobApplicationResponse.builder()
                .id(application.getId())
                .company(application.getCompany().getName())
                .position(application.getPosition())
                .status(application.getStatus())
                .submittedDate(application.getSubmittedDate())
                .closedDate(application.getClosedDate())
                .resumeVersion(application.getResumeVersion())
                .url(application.getUrl())
                .locations(application.getLocations().stream().map(Location::getName)
                        .sorted(String.CASE_INSENSITIVE_ORDER).toList())
                .build();
    }
}
