package com.rams.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateBookingDto {

    @NotNull
    private Long resourceId;

    @NotNull(message = "Start date & time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End date & time is required")
    private LocalDateTime endTime;

    @NotBlank(message = "Purpose is required")
    private String purpose;
}
