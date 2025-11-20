package sg.konnect.dto.application;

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
public class ApplicationResponse {
    
    private UUID id;
    private UUID jobId;
    private String jobTitle;
    private String companyName;
    private String companyLogo;
    private UUID jobSeekerId;
    private String jobSeekerName;
    private String jobSeekerEmail;
    private String status;
    private String coverLetter;
    private String resumeUrl;
    private BigDecimal expectedSalary;
    private LocalDate availableFrom;
    private String notes;
    private LocalDateTime viewedAt;
    private LocalDateTime shortlistedAt;
    private LocalDateTime rejectedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

