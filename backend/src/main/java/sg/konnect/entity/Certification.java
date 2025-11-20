package sg.konnect.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "certifications", indexes = {
    @Index(name = "idx_certification_user", columnList = "user_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private JobSeekerProfile jobSeekerProfile;
    
    @NotBlank
    @Column(nullable = false)
    private String name;
    
    @Column(name = "issuing_organization")
    private String issuingOrganization;
    
    @Column(name = "issue_date")
    private LocalDate issueDate;
    
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    
    @Column(name = "credential_id", length = 100)
    private String credentialId;
    
    @Column(name = "credential_url")
    private String credentialUrl;
    
    @Column(name = "certificate_file_url")
    private String certificateFileUrl;
    
    @Column(name = "is_verified")
    private Boolean isVerified = false;
    
    @Column(name = "certification_type", length = 50)
    @Enumerated(EnumType.STRING)
    private CertificationType certificationType;
    
    @Column(name = "photo_url")
    private String photoUrl; // For uploaded certificate photos
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum CertificationType {
        // Construction & Trades
        FORKLIFT,
        CRANE_OPERATOR,
        SCAFFOLDING,
        WELDING,
        ELECTRICAL,
        PLUMBING,
        HVAC,
        
        // Transportation
        DRIVING_LICENSE_CLASS_2,
        DRIVING_LICENSE_CLASS_3,
        DRIVING_LICENSE_CLASS_4,
        DRIVING_LICENSE_CLASS_5,
        COMMERCIAL_VEHICLE,
        
        // Healthcare
        FIRST_AID,
        CPR,
        CNA,
        MEDICAL_ASSISTANT,
        PATIENT_CARE,
        
        // Food & Beverage
        FOOD_HANDLER,
        FOOD_SAFETY,
        HACCP,
        ALCOHOL_SERVICE,
        BARISTA,
        
        // Security
        SECURITY_LICENSE,
        CROWD_CONTROL,
        FIRE_SAFETY,
        
        // General
        WORKPLACE_SAFETY,
        HEIGHT_WORK,
        CONFINED_SPACE,
        HAZMAT,
        OTHER
    }
}

