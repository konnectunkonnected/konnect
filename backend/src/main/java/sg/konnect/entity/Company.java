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

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_company_slug", columnList = "slug"),
    @Index(name = "idx_company_industry", columnList = "industry")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotBlank
    @Column(nullable = false)
    private String name;
    
    @Column(unique = true)
    private String slug;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(length = 100)
    private String industry;
    
    @Column(name = "company_size", length = 50)
    private String companySize;
    
    @Column(name = "logo_url")
    private String logoUrl;
    
    @Column(name = "cover_photo_url")
    private String coverPhotoUrl;
    
    @Column(name = "website_url")
    private String websiteUrl;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "postal_code", length = 10)
    private String postalCode;
    
    @Column(length = 20)
    private String phone;
    
    private String email;
    
    @Column(length = 20)
    private String uen; // Singapore Unique Entity Number
    
    @Column(name = "is_verified")
    private Boolean isVerified = false;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<EmployerProfile> employerProfiles = new HashSet<>();
    
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Job> jobs = new HashSet<>();
    
    @PrePersist
    protected void onCreate() {
        if (slug == null && name != null) {
            slug = generateSlug(name);
        }
    }
    
    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }
}

