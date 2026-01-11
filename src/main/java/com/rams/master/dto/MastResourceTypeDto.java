package com.rams.master.dto;

import com.rams.enums.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MastResourceTypeDto {

	private Long id;

	@NotBlank(message = "Resource type name is required")
	@Size(max = 50, message = "Resource type name must be between 2 and 50 characters")
	private String name;

	@Size(max = 255, message = "Description can be max 255 characters")
	private String description;

	@NotNull(message = "Status is required")
	private Status status;
}
