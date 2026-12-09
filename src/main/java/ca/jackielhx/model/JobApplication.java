package ca.jackielhx.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import ca.jackielhx.ApplicationException;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
public class JobApplication {

    public enum ApplicationStatus {
        APPLIED,
        PENDING,
        CLOSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String position;

    @Column(nullable = false)
    private ApplicationStatus status;

    @Convert(converter = LocalDateStringConverter.class)
    @Column(name = "submitted_date", nullable = false)
    private LocalDate submittedDate;

    @Convert(converter = LocalDateStringConverter.class)
    @Column(name = "closed_date")
    private LocalDate closedDate;

    @Column(name = "resume_version")
    private String resumeVersion;

    private String url;

    @ManyToMany
    @JoinTable(name = "application_locations", joinColumns = @JoinColumn(name = "application_id"), inverseJoinColumns = @JoinColumn(name = "location_id"))
    private Set<Location> locations = new HashSet<>();

    @PrePersist
    @PreUpdate
    void validateClosedDate() {
        if ((status == ApplicationStatus.CLOSED) != (closedDate != null)) {
            String fix = status == ApplicationStatus.CLOSED
                    ? "CLOSED applications must have a closed date. Provide the date the application was closed."
                    : String.format(
                            "%s applications cannot have a closed date. Remove the closed date from this application.",
                            status);
            String message = String.format(
                    "The %s application at %s has status %s and closed date %s. %s",
                    position, company.getName(), status, closedDate, fix);
            log.info("invalid application state status {} with closed date {}", status, closedDate);
            throw new ApplicationException(message);
        }
    }

    public void closeApplication(LocalDate date) {
        status = ApplicationStatus.CLOSED;
        closedDate = date;
    }

    public void reopenApplication(ApplicationStatus status) {
        if (status == ApplicationStatus.CLOSED)
            throw new ApplicationException(
                    "An application cannot be reopened with status CLOSED. Use APPLIED or PENDING instead.");

        this.status = status;
        closedDate = null;
    }
}
