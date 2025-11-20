package sg.konnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "applications", 
    indexes = {
        @Index(name = "idx_application_job", columnList = "job_id"),
        @Index(name = "idx_application_seeker", columnList = "job_seeker_id"),
        @Index(name = "idx_application_status", columnList = "status")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_job_seeker", columnNames = {"job_id", "job_seeker_id"})
    }
)
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;
    
    @ManyToOne
    @JoinColumn(name = "job_seeker_id", nullable = false)
    private User jobSeeker;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;
    
    @Column(name = "cover_letter", columnDefinition = "TEXT")
    private String coverLetter;
    
    @Column(name = "resume_url")
    private String resumeUrl;
    
    @Column(name = "expected_salary", precision = 10, scale = 2)
    private BigDecimal expectedSalary;
    
    @Column(name = "available_from")
    private LocalDate availableFrom;
    
    @Column(columnDefinition = "TEXT")
    private String notes; // Employer notes
    
    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;
    
    @Column(name = "shortlisted_at")
    private LocalDateTime shortlistedAt;
    
    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum ApplicationStatus {
        SUBMITTED,
        VIEWED,
        SHORTLISTED,
        INTERVIEW_SCHEDULED,
        INTERVIEW_COMPLETED,
        OFFERED,
        ACCEPTED,
        REJECTED,
        WITHDRAWN
    }
    
    public void markAsViewed() {
        if (this.viewedAt == null) {
            this.viewedAt = LocalDateTime.now();
            if (this.status == ApplicationStatus.SUBMITTED) {
                this.status = ApplicationStatus.VIEWED;
            }
        }
    }
    
    public void shortlist() {
        this.status = ApplicationStatus.SHORTLISTED;
        this.shortlistedAt = LocalDateTime.now();
    }
    
    public void reject() {
        this.status = ApplicationStatus.REJECTED;
        this.rejectedAt = LocalDateTime.now();
    }
}

