package com.rams.master.dto;

import com.rams.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MastResourceDto {

	private Long id;

	/* ---------- BUSINESS ---------- */

	@NotNull(message = "Location is required")
	private Long locationId;

	@NotNull(message = "Resource type is required")
	private Long resourceTypeId;

	private String description;

	@NotNull(message = "Status is required")
	private Status status;
}
