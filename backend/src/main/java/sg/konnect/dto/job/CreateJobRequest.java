package sg.konnect.dto.job;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateJobRequest {
    
    @NotNull(message = "Company ID is required")
    private UUID companyId;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    private String requirements;
    private String responsibilities;
    private String benefits;
    
    @NotBlank(message = "Job type is required")
    private String jobType; // FULL_TIME, PART_TIME, CONTRACT, TEMPORARY, INTERNSHIP
    
    private String industry;
    private String category;
    
    @NotBlank(message = "Location is required")
    private String location;
    
    private String postalCode;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency = "SGD";
    private String salaryPeriod; // HOURLY, DAILY, WEEKLY, MONTHLY, YEARLY
    private Boolean workPermitSponsorship = false;
    private String[] requiredWorkPermitTypes;
    private Integer experienceRequired;
    private String educationLevel;
    private Integer positionsAvailable = 1;
    private LocalDate applicationDeadline;
    private Boolean isFeatured = false;
    private Boolean isUrgent = false;
}

