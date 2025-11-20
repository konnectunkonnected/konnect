package sg.konnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Quick Apply tracking for blue-collar jobs
 * Allows job seekers to apply with minimal information
 */
@Entity
@Table(name = "quick_applies", indexes = {
    @Index(name = "idx_quick_apply_job", columnList = "job_id"),
    @Index(name = "idx_quick_apply_user", columnList = "user_id"),
    @Index(name = "idx_quick_apply_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_one_quick_apply_per_job", columnNames = {"user_id", "job_id"})
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuickApply {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;
    
    @Column(name = "phone_number", length = 20, nullable = false)
    private String phoneNumber;
    
    @Column(name = "available_start_date")
    private String availableStartDate; // e.g., "Immediately", "1 week", "2 weeks"
    
    @Column(name = "has_required_skills")
    private Boolean hasRequiredSkills;
    
    @Column(name = "has_transportation")
    private Boolean hasTransportation;
    
    @Column(columnDefinition = "TEXT")
    private String additionalNotes;
    
    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private QuickApplyStatus status = QuickApplyStatus.SUBMITTED;
    
    @Column(name = "viewed_by_employer")
    private Boolean viewedByEmployer = false;
    
    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;
    
    @Column(name = "converted_to_full_application")
    private Boolean convertedToFullApplication = false;
    
    @Column(name = "application_id")
    private UUID applicationId; // If converted to full application
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum QuickApplyStatus {
        SUBMITTED,
        VIEWED,
        SHORTLISTED,
        CONTACTED,
        REJECTED,
        CONVERTED
    }
}

