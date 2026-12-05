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
            log.info("status CLOSED must not have a defined application closed date");
            throw new ApplicationException("application close date must be set if and only if status is CLOSED");
        }
    }

    public void closeApplication(LocalDate date) {
        status = ApplicationStatus.CLOSED;
        closedDate = date;
    }

    public void reopenApplication(ApplicationStatus status) {
        if (status == ApplicationStatus.CLOSED)
            throw new ApplicationException("cannot reopen an application with status CLOSED");

        this.status = status;
        closedDate = null;
    }
}
