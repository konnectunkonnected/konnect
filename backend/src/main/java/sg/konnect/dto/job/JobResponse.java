package sg.konnect.dto.job;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    
    private UUID id;
    private String title;
    private String slug;
    private String description;
    private String requirements;
    private String responsibilities;
    private String benefits;
    private String jobType;
    private String industry;
    private String category;
    private String location;
    private String postalCode;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String salaryPeriod;
    private Boolean workPermitSponsorship;
    private String[] requiredWorkPermitTypes;
    private Integer experienceRequired;
    private String educationLevel;
    private Integer positionsAvailable;
    private LocalDate applicationDeadline;
    private String status;
    private Boolean isFeatured;
    private Boolean isUrgent;
    private Integer viewsCount;
    private Integer applicationsCount;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private LocalDateTime expiresAt;
    
    // Company info
    private UUID companyId;
    private String companyName;
    private String companyLogo;
    private String companyIndustry;
}

