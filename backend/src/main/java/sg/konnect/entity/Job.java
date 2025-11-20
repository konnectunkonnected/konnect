package sg.konnect.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "jobs", indexes = {
    @Index(name = "idx_job_company", columnList = "company_id"),
    @Index(name = "idx_job_status", columnList = "status"),
    @Index(name = "idx_job_location", columnList = "location"),
    @Index(name = "idx_job_category", columnList = "category"),
    @Index(name = "idx_job_published", columnList = "published_at")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @ManyToOne
    @JoinColumn(name = "posted_by")
    private User postedBy;
    
    @NotBlank
    @Column(nullable = false)
    private String title;
    
    private String slug;
    
    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String requirements;
    
    @Column(columnDefinition = "TEXT")
    private String responsibilities;
    
    @Column(columnDefinition = "TEXT")
    private String benefits;
    
    @Column(name = "job_type", length = 50)
    @Enumerated(EnumType.STRING)
    private JobType jobType;
    
    @Column(length = 100)
    private String industry;
    
    @Column(length = 100)
    private String category;
    
    @Column(length = 255)
    private String location;
    
    @Column(name = "postal_code", length = 10)
    private String postalCode;
    
    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;
    
    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;
    
    @Column(name = "salary_min", precision = 10, scale = 2)
    private BigDecimal salaryMin;
    
    @Column(name = "salary_max", precision = 10, scale = 2)
    private BigDecimal salaryMax;
    
    @Column(name = "salary_currency", length = 3)
    private String salaryCurrency = "SGD";
    
    @Column(name = "salary_period", length = 20)
    @Enumerated(EnumType.STRING)
    private SalaryPeriod salaryPeriod;
    
    @Column(name = "work_permit_sponsorship")
    private Boolean workPermitSponsorship = false;

    // Temporarily commented out due to Hibernate array type issue
    // @Column(name = "required_work_permit_types")
    // private String requiredWorkPermitTypes;

    @Column(name = "experience_required")
    private Integer experienceRequired;
    
    @Column(name = "education_level", length = 50)
    private String educationLevel;
    
    @Column(name = "positions_available")
    private Integer positionsAvailable = 1;
    
    @Column(name = "application_deadline")
    private LocalDate applicationDeadline;
    
    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.DRAFT;
    
    @Column(name = "is_featured")
    private Boolean isFeatured = false;
    
    @Column(name = "is_urgent")
    private Boolean isUrgent = false;
    
    @Column(name = "views_count")
    private Integer viewsCount = 0;
    
    @Column(name = "applications_count")
    private Integer applicationsCount = 0;
    
    // Blue-collar specific fields
    @Column(name = "shift_type", length = 20)
    @Enumerated(EnumType.STRING)
    private ShiftType shiftType;
    
    @Column(name = "shift_start_time")
    private String shiftStartTime; // e.g., "06:00"
    
    @Column(name = "shift_end_time")
    private String shiftEndTime; // e.g., "14:00"
    
    @Column(name = "hourly_rate_min", precision = 10, scale = 2)
    private BigDecimal hourlyRateMin;
    
    @Column(name = "hourly_rate_max", precision = 10, scale = 2)
    private BigDecimal hourlyRateMax;
    
    @Column(name = "immediate_hire")
    private Boolean immediateHire = false;
    
    @Column(name = "same_day_pay")
    private Boolean sameDayPay = false;
    
    @Column(name = "transportation_provided")
    private Boolean transportationProvided = false;
    
    @Column(name = "uniform_provided")
    private Boolean uniformProvided = false;
    
    @Column(name = "meals_provided")
    private Boolean mealsProvided = false;
    
    @Column(name = "accommodation_provided")
    private Boolean accommodationProvided = false;
    
    @Column(name = "overtime_available")
    private Boolean overtimeAvailable = false;
    
    @Column(name = "overtime_rate_multiplier", precision = 3, scale = 2)
    private BigDecimal overtimeRateMultiplier = new BigDecimal("1.5");
    
    @Column(name = "physical_demands", length = 50)
    @Enumerated(EnumType.STRING)
    private PhysicalDemands physicalDemands;
    
    @Column(name = "language_requirements", columnDefinition = "TEXT")
    private String languageRequirements; // Comma-separated: ENGLISH,MANDARIN,MALAY
    
    @Column(name = "quick_apply_enabled")
    private Boolean quickApplyEnabled = true;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Application> applications = new HashSet<>();
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<JobSkill> jobSkills = new HashSet<>();
    
    public enum JobType {
        FULL_TIME,
        PART_TIME,
        CONTRACT,
        TEMPORARY,
        INTERNSHIP
    }
    
    public enum SalaryPeriod {
        HOURLY,
        DAILY,
        WEEKLY,
        MONTHLY,
        YEARLY
    }
    
    public enum JobStatus {
        DRAFT,
        ACTIVE,
        PAUSED,
        CLOSED,
        FILLED
    }
    
    public enum ShiftType {
        MORNING,      // 6 AM - 2 PM
        AFTERNOON,    // 2 PM - 10 PM
        NIGHT,        // 10 PM - 6 AM
        SPLIT,        // Split shifts
        FLEXIBLE,     // Flexible hours
        ROTATING      // Rotating shifts
    }
    
    public enum PhysicalDemands {
        LIGHT,        // Minimal physical activity
        MODERATE,     // Some lifting/standing
        HEAVY,        // Frequent heavy lifting
        VERY_HEAVY    // Strenuous physical labor
    }
    
    @PrePersist
    protected void onCreate() {
        if (slug == null && title != null) {
            slug = generateSlug(title);
        }
    }
    
    private String generateSlug(String title) {
        String baseSlug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
        return baseSlug + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    public void incrementViewCount() {
        this.viewsCount = (this.viewsCount == null ? 0 : this.viewsCount) + 1;
    }
    
    public void incrementApplicationCount() {
        this.applicationsCount = (this.applicationsCount == null ? 0 : this.applicationsCount) + 1;
    }
}

