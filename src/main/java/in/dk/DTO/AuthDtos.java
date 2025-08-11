package in.dk.DTO;

import jakarta.validation.constraints.*;

public class AuthDtos {

    public record RegisterRequest(
        @NotBlank(message = "Name is required")
        String name,

        @NotNull(message = "Contact is required")
        @Pattern(
            regexp = "^\\+91[6-9]\\d{9}$",
            message = "Phone number must start with +91 and a 10-digit number beginning with 6-9"
        )
        String contact,

        @NotBlank(message = "Email is required")
        @Pattern(
            regexp = "^[a-zA-Z0-9._%+-]+@(gmail\\.com|yoho\\.com)$",
            message = "Email must be from '@gmai.com' or '@yoho.com'"
        )
        String email,

        @NotBlank(message = "Password is required")
        @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
            message = "Password must have at least 8 characters, one uppercase, one lowercase, one number, and one special character"
        )
        String pass,

        @NotBlank(message = "Role is required")
        String role
    ) {}

    public record AuthRequest(
        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Password is required")
        String pass
    ) {}

    public record AuthResponse(String accessToken, String refreshToken) {}
}
