package sg.konnect.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import sg.konnect.entity.User;

@Data
public class RegisterRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Size(max = 20, message = "Phone number should not exceed 20 characters")
    private String phone;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name should not exceed 100 characters")
    private String firstName;
    
    @Size(max = 100, message = "Last name should not exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "User type is required")
    private String userType; // JOB_SEEKER or EMPLOYER
    
    @Size(max = 10, message = "Preferred language should not exceed 10 characters")
    private String preferredLanguage = "en";
}

