package com.rams.usermanagement.dto;

import com.rams.enums.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDto {

	private Long id;

	@NotBlank(message = "Full name is required")
	@Pattern(regexp = "^$|^[A-Za-z ]+$", message = "Full name must contain only letters")
	private String fullName;

	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email")
	private String email;

	@NotBlank(message = "Mobile number is required")
	@Pattern(regexp = "^$|^[6-9][0-9]{9}$", message = "Invalid mobile number")
	private String mobileNumber;

	@NotBlank(message = "Position is required")
	@Pattern(regexp = "^$|^[A-Za-z ]+$", message = "Position must contain only letters")
	private String position;

	private String password;

	@NotNull(message = "Role is required")
	private Role role;
}
