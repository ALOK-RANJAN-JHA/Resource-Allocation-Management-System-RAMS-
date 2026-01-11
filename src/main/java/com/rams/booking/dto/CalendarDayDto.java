package com.rams.booking.dto;

import java.time.LocalDate;
import java.util.List;

import com.rams.booking.entity.Booking;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CalendarDayDto {

    private LocalDate date;
    private boolean currentMonth;
    private List<Booking> bookings;
}
