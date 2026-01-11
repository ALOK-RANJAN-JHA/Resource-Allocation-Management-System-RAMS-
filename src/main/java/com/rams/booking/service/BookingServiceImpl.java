package com.rams.booking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rams.booking.dto.CreateBookingDto;
import com.rams.booking.entity.Booking;
import com.rams.booking.repository.BookingRepository;
import com.rams.booking.util.BookingTimePolicy;
import com.rams.enums.BookingStatus;
import com.rams.enums.Status;
import com.rams.master.entity.MastResource;
import com.rams.master.service.MastResourceService;
import com.rams.usermanagement.service.UserService;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

	private final BookingRepository bookingRepository;
	private final MastResourceService resourceService;
	private final UserService userService;
	private final SecurityUtil securityUtil;

	@Override
	public List<Booking> getBookingsByResource(Long resourceId) {
		return bookingRepository.findByResourceIdAndStatusOrderByStartTimeAsc(resourceId, BookingStatus.CONFIRMED);
	}

	@Override
	public Booking createBooking(CreateBookingDto dto, Long currentUserId) {

		MastResource resource = resourceService.getById(dto.getResourceId());

		if (resource.getStatus() != Status.ACTIVE) {
			throw new IllegalStateException("Resource is not active");
		}

		validateBusinessHours(dto.getStartTime(), dto.getEndTime());
		if (dto.getPurpose() == null)
			throw new IllegalArgumentException("Purpose is required");

		boolean conflict = bookingRepository.existsOverlappingBooking(dto.getResourceId(), dto.getStartTime(),
				dto.getEndTime());

		Booking booking = new Booking();
		booking.setResource(resource);
		booking.setUser(userService.getById(currentUserId));
		booking.setStartTime(dto.getStartTime());
		booking.setEndTime(dto.getEndTime());
		booking.setPurpose(dto.getPurpose());
		booking.setCreatedBy(currentUserId);
		booking.setCreatedAt(LocalDateTime.now());

		if (conflict) {
			booking.setStatus(BookingStatus.REQUESTED);
		} else {
			booking.setStatus(BookingStatus.CONFIRMED);
		}

		return bookingRepository.save(booking);
	}

	private void validateBusinessHours(LocalDateTime start, LocalDateTime end) {

		LocalDateTime now = LocalDateTime.now();
		if (start == null) {
			throw new IllegalArgumentException("Start date & time is required");
		}
		if (end == null) {
			throw new IllegalArgumentException("End date & time is required");
		}

		if (start.isBefore(now)) {
			throw new IllegalArgumentException("Booking start time must be in the future");
		}

		if (start.isBefore(now.plusHours(1))) {
			throw new IllegalArgumentException("Booking must be at least 1 hour in advance");
		}

		if (!start.toLocalDate().equals(end.toLocalDate())) {
			throw new IllegalArgumentException("Booking must be within the same day");
		}

		if (!start.isBefore(end)) {
			throw new IllegalArgumentException("Start time must be before end time");
		}

		if (start.toLocalTime().isBefore(BookingTimePolicy.START_TIME)
				|| end.toLocalTime().isAfter(BookingTimePolicy.END_TIME)) {

			throw new IllegalArgumentException("Bookings allowed only between 09:00 and 21:00");
		}
	}

	@Override
	public List<Booking> getBookingsForUser(Long userId) {
		return bookingRepository.findByUserIdOrderByStartTimeDesc(userId);
	}

	@Override
	@Transactional
	public void cancelBooking(Long bookingId, Long currentUserId) {

		Booking booking;

		// ADMIN can cancel ANY booking
		if (securityUtil.isAdmin()) {
			booking = bookingRepository.findById(bookingId)
					.orElseThrow(() -> new IllegalArgumentException("Booking not found"));
		}
		// USER can cancel ONLY own booking
		else {
			booking = bookingRepository.findByIdAndUserId(bookingId, currentUserId)
					.orElseThrow(() -> new IllegalArgumentException("Booking not found or access denied"));
		}

		if (booking.getStatus() == BookingStatus.CANCELLED) {
			throw new IllegalStateException("Booking already cancelled");
		}
		LocalDateTime now = LocalDateTime.now();
		if (now.isAfter(booking.getEndTime())) {
			throw new IllegalStateException("You are not allowed to cancel Past Booking");
		}

		booking.setStatus(BookingStatus.CANCELLED);
		booking.setCancelledBy(userService.getById(currentUserId));
		booking.setCancelledAt(LocalDateTime.now());

		bookingRepository.save(booking);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Booking> getPendingBookings() {
		return bookingRepository.findUpcomingByStatus(BookingStatus.REQUESTED, LocalDateTime.now());
	}

	@Override
	@Transactional
	public void approveBooking(Long bookingId, Long adminId) {

		Booking request = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new IllegalArgumentException("Booking not found"));

		if (request.getStatus() != BookingStatus.REQUESTED) {
			throw new IllegalStateException("Booking is not pending approval");
		}

		LocalDateTime now = LocalDateTime.now();
		if (now.isAfter(request.getStartTime())) {
			throw new IllegalStateException("Past bookings cannot be Approved");
		}

		// Find overlapping confirmed bookings
		List<Booking> conflicts = bookingRepository.findConflictingConfirmedBookings(request.getResource().getId(),
				request.getStartTime(), request.getEndTime());

		// Cancel existing confirmed bookings
		for (Booking b : conflicts) {
			b.setStatus(BookingStatus.CANCELLED);
			b.setCancelledBy(userService.getById(adminId));
			b.setCancelledAt(LocalDateTime.now());
		}

		// Approve requested booking
		request.setStatus(BookingStatus.CONFIRMED);

		bookingRepository.saveAll(conflicts);
		bookingRepository.save(request);
	}

	@Override
	@Transactional
	public void rejectBooking(Long bookingId, Long adminId) {

		Booking request = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new IllegalArgumentException("Booking not found"));

		if (request.getStatus() != BookingStatus.REQUESTED) {
			throw new IllegalStateException("Booking is not pending approval");
		}
		LocalDateTime now = LocalDateTime.now();
		if (now.isAfter(request.getStartTime())) {
			throw new IllegalStateException("Past bookings cannot be rejected");
		}

		request.setStatus(BookingStatus.CANCELLED);
		request.setCancelledBy(userService.getById(adminId));
		request.setCancelledAt(LocalDateTime.now());

		bookingRepository.save(request);
	}

	@Override
	@Transactional(readOnly = true)
	public Map<LocalDate, List<Booking>> getMonthlyBookings(Long resourceId, YearMonth month) {

		LocalDateTime start = month.atDay(1).atStartOfDay();
		LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

		List<Booking> bookings = bookingRepository.findConfirmedBookingsForMonth(resourceId, start, end);

		return bookings.stream().collect(
				Collectors.groupingBy(b -> b.getStartTime().toLocalDate(), LinkedHashMap::new, Collectors.toList()));
	}

	@Override
	@Transactional(readOnly = true)
	public List<Booking> getUpcomingBookings() {
		return bookingRepository.findUpcomingBookings(BookingStatus.CONFIRMED, LocalDateTime.now());
	}

}
