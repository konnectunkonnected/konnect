package sg.konnect.dto.application;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateApplicationRequest {
    
    @NotNull(message = "Job ID is required")
    private UUID jobId;
    
    private String coverLetter;
    private String resumeUrl;
    private BigDecimal expectedSalary;
    private LocalDate availableFrom;
}

