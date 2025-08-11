package in.dk.DTO;

import jakarta.validation.constraints.*;

public class UserValidate {
	

	    @NotBlank(message = "Email is required")
	    @Pattern(
	        regexp = "^[a-zA-Z0-9._%+-]+@(gmail\\.com|yoho\\.com)$",
	        message = "Email must be from '@gmai.com' or '@yoho.com'"
	    )
	    private String email;

	    @NotBlank(message = "Password is required")
	    @Pattern(
	        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$",
	        message = "Password must have at least 8 characters, one uppercase, one lowercase, one number, and one special character"
	    )
	    private String password;

	    @NotNull(message = "Phone number is required")
	    @Pattern(
	        regexp = "^\\+91[6-9]\\d{9}$",
	        message = "Phone number must start with +91 and a 10-digit number beginning with 6-9"
	    )
	    private String contact;
	    
	    @NotBlank(message = "Role is required")
	    private String role;

	
	    public String getEmail() {
	        return email;
	    }

	    public void setEmail(String email) {
	        this.email = email;
	    }

	    public String getPassword() {
	        return password;
	    }

	    public void setPassword(String password) {
	        this.password = password;
	    }

	    public String getContact() {
	        return contact;
	    }

	    public void setContact(String phoneNumber) {
	        this.contact = phoneNumber;
	    }

		public String getRole() {
			return role;
		}

		public void setRole(String role) {
			this.role = role;
		}
	    
	    
	}

