package in.dk.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class PasswordResetDTO {

	    public record ForgotPasswordRequest(
	        @NotBlank(message = "Email is required")
	        @Email(message = "Invalid email format")
	        String email
	    ) {}

	    public record ResetPasswordRequest(
	        @NotBlank(message = "Reset token is required")
	        String token,

	        @NotBlank(message = "New password is required")
	        @Pattern(
	            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
	            message = "Password must have at least 8 characters, one uppercase, one lowercase, one number, and one special character"
	        )
	        String password
	    ) {}
	}
