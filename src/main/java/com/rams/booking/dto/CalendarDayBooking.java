package com.rams.booking.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class CalendarDayBooking {
    private LocalTime start;
    private LocalTime end;
    private String purpose;
    private String bookedBy;
}
