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
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "job_seeker_profiles", indexes = {
    @Index(name = "idx_job_seeker_user", columnList = "user_id"),
    @Index(name = "idx_work_permit_type", columnList = "work_permit_type")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSeekerProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Column(length = 20)
    private String gender;
    
    @Column(length = 50)
    private String nationality;
    
    @Column(name = "work_permit_type", length = 50)
    @Enumerated(EnumType.STRING)
    private WorkPermitType workPermitType;
    
    @Column(name = "work_permit_number", length = 50)
    private String workPermitNumber;
    
    @Column(name = "work_permit_expiry")
    private LocalDate workPermitExpiry;
    
    @Column(name = "current_location", length = 100)
    private String currentLocation;
    
    // Stored as comma-separated values for H2 compatibility
    @Column(name = "preferred_locations", columnDefinition = "TEXT")
    private String preferredLocations;
    
    @Column(name = "expected_salary_min", precision = 10, scale = 2)
    private BigDecimal expectedSalaryMin;
    
    @Column(name = "expected_salary_max", precision = 10, scale = 2)
    private BigDecimal expectedSalaryMax;
    
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;
    
    @Column(name = "resume_url")
    private String resumeUrl;
    
    @Column(columnDefinition = "TEXT")
    private String bio;
    
    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private Availability availability;
    
    // Blue-collar specific fields
    @Column(name = "has_transportation")
    private Boolean hasTransportation = false;
    
    @Column(name = "preferred_distance_km")
    private Integer preferredDistanceKm = 10; // Max distance willing to travel
    
    @Column(name = "preferred_shifts", columnDefinition = "TEXT")
    private String preferredShifts; // Comma-separated: MORNING,AFTERNOON,NIGHT
    
    @Column(name = "available_days", columnDefinition = "TEXT")
    private String availableDays; // Comma-separated: MON,TUE,WED,THU,FRI,SAT,SUN
    
    @Column(name = "languages_spoken", columnDefinition = "TEXT")
    private String languagesSpoken; // Comma-separated: ENGLISH,MANDARIN,MALAY,TAMIL
    
    @Column(name = "preferred_hourly_rate", precision = 10, scale = 2)
    private BigDecimal preferredHourlyRate;
    
    @Column(name = "can_start_immediately")
    private Boolean canStartImmediately = false;
    
    @Column(name = "profile_photo_url")
    private String profilePhotoUrl;
    
    @Column(name = "id_photo_url")
    private String idPhotoUrl; // For ID verification
    
    @Column(name = "phone_verified")
    private Boolean phoneVerified = false;
    
    @Column(name = "profile_completeness")
    private Integer profileCompleteness = 0; // Percentage 0-100
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "jobSeekerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserSkill> skills = new HashSet<>();

    @OneToMany(mappedBy = "jobSeekerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Certification> certifications = new HashSet<>();
    
    public enum WorkPermitType {
        WORK_PERMIT,
        S_PASS,
        EMPLOYMENT_PASS,
        DEPENDENT_PASS,
        LONG_TERM_VISIT_PASS
    }
    
    public enum Availability {
        IMMEDIATE,
        ONE_WEEK,
        TWO_WEEKS,
        ONE_MONTH,
        NEGOTIABLE
    }
}

