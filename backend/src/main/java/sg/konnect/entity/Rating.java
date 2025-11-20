package sg.konnect.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Rating system for employers and job seekers
 * Helps build trust in the blue-collar job marketplace
 */
@Entity
@Table(name = "ratings", indexes = {
    @Index(name = "idx_rating_rater", columnList = "rater_id"),
    @Index(name = "idx_rating_rated", columnList = "rated_user_id"),
    @Index(name = "idx_rating_application", columnList = "application_id")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_one_rating_per_application", columnNames = {"rater_id", "application_id"})
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rating {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "rater_id", nullable = false)
    private User rater; // Person giving the rating
    
    @ManyToOne
    @JoinColumn(name = "rated_user_id", nullable = false)
    private User ratedUser; // Person receiving the rating
    
    @ManyToOne
    @JoinColumn(name = "application_id", nullable = false)
    private Application application; // Related job application
    
    @Column(name = "rating_type", length = 20)
    @Enumerated(EnumType.STRING)
    private RatingType ratingType; // EMPLOYER_TO_WORKER or WORKER_TO_EMPLOYER
    
    // Overall rating
    @Min(1)
    @Max(5)
    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating;
    
    // Detailed ratings for workers
    @Min(1)
    @Max(5)
    @Column(name = "punctuality")
    private Integer punctuality;
    
    @Min(1)
    @Max(5)
    @Column(name = "work_quality")
    private Integer workQuality;
    
    @Min(1)
    @Max(5)
    @Column(name = "communication")
    private Integer communication;
    
    @Min(1)
    @Max(5)
    @Column(name = "reliability")
    private Integer reliability;
    
    @Min(1)
    @Max(5)
    @Column(name = "professionalism")
    private Integer professionalism;
    
    // Detailed ratings for employers
    @Min(1)
    @Max(5)
    @Column(name = "payment_on_time")
    private Integer paymentOnTime;
    
    @Min(1)
    @Max(5)
    @Column(name = "work_environment")
    private Integer workEnvironment;
    
    @Min(1)
    @Max(5)
    @Column(name = "job_description_accuracy")
    private Integer jobDescriptionAccuracy;
    
    @Column(columnDefinition = "TEXT")
    private String comment;
    
    @Column(name = "would_hire_again")
    private Boolean wouldHireAgain; // For employers
    
    @Column(name = "would_work_again")
    private Boolean wouldWorkAgain; // For workers
    
    @Column(name = "is_verified")
    private Boolean isVerified = false; // Verified through completed job
    
    @Column(name = "is_reported")
    private Boolean isReported = false;
    
    @Column(name = "report_reason", columnDefinition = "TEXT")
    private String reportReason;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum RatingType {
        EMPLOYER_TO_WORKER,  // Employer rating a job seeker
        WORKER_TO_EMPLOYER   // Job seeker rating an employer
    }
    
    /**
     * Calculate average detailed rating based on rating type
     */
    public Double getAverageDetailedRating() {
        if (ratingType == RatingType.EMPLOYER_TO_WORKER) {
            int count = 0;
            int sum = 0;
            
            if (punctuality != null) { sum += punctuality; count++; }
            if (workQuality != null) { sum += workQuality; count++; }
            if (communication != null) { sum += communication; count++; }
            if (reliability != null) { sum += reliability; count++; }
            if (professionalism != null) { sum += professionalism; count++; }
            
            return count > 0 ? (double) sum / count : 0.0;
        } else {
            int count = 0;
            int sum = 0;
            
            if (paymentOnTime != null) { sum += paymentOnTime; count++; }
            if (workEnvironment != null) { sum += workEnvironment; count++; }
            if (jobDescriptionAccuracy != null) { sum += jobDescriptionAccuracy; count++; }
            if (communication != null) { sum += communication; count++; }
            
            return count > 0 ? (double) sum / count : 0.0;
        }
    }
}

