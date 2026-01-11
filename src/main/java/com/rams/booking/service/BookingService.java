package com.rams.booking.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import com.rams.booking.dto.CreateBookingDto;
import com.rams.booking.entity.Booking;

public interface BookingService {
	 List<Booking> getBookingsByResource(Long resourceId);
    
    Booking createBooking(CreateBookingDto dto, Long currentUserId);
    
    List<Booking> getBookingsForUser(Long userId);

    void cancelBooking(Long bookingId, Long currentUserId);
    
    List<Booking> getPendingBookings();

    void approveBooking(Long bookingId, Long adminId);

    void rejectBooking(Long bookingId, Long adminId);
    
    Map<LocalDate, List<Booking>> getMonthlyBookings(Long resourceId, YearMonth month);
    
    //for admin only    
    List<Booking> getUpcomingBookings();
    
}

