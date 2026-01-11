package com.rams.master.dto;

import com.rams.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MastLocationDto {

	private Long id;

	@NotBlank(message = "Location name is required")
	@Size(max = 100, message = "Location name must be less than 100 characters")
	private String name;

	@Size(max = 255, message = "Description can be max 255 characters")
	private String description;

	@NotNull(message = "Status is required")
	private Status status;

	@NotNull(message = "Floor is required")
	private Long floorId;
}
