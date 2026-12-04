package ca.jackielhx.service;

import java.time.LocalDate;
import java.util.List;

import ca.jackielhx.model.JobApplication.ApplicationStatus;
import ca.jackielhx.model.JobApplication;
import ca.jackielhx.model.Location;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class JobApplicationSummary {

    @NotNull
    Long id;

    @NotNull
    String company;

    @NotNull
    String position;

    @NotNull
    ApplicationStatus status;

    @NotNull
    LocalDate submittedDate;

    LocalDate closedDate;

    String resumeVersion;

    String url;

    @NotNull
    List<String> locations;

    public static JobApplicationSummary from(JobApplication application) {
        return JobApplicationSummary.builder()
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
