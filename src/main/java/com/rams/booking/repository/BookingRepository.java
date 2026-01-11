package com.rams.booking.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rams.booking.entity.Booking;
import com.rams.enums.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByResourceIdAndStatusOrderByStartTimeAsc(Long resourceId, BookingStatus status);

	@Query("""
			    SELECT COUNT(b) > 0 FROM Booking b
			    WHERE b.resource.id = :resourceId
			      AND b.status = 'CONFIRMED'
			      AND b.startTime < :end
			      AND b.endTime > :start
			""")
	boolean existsOverlappingBooking(@Param("resourceId") Long resourceId, @Param("start") LocalDateTime start,
			@Param("end") LocalDateTime end);

	// Pending approvals (ADMIN)
	@Query("""
			    SELECT b FROM Booking b
			    WHERE b.status = :status
			      AND b.startTime >= :now
			    ORDER BY b.createdAt ASC
			""")
	List<Booking> findUpcomingByStatus(@Param("status") BookingStatus status, @Param("now") LocalDateTime now);

	// Find conflicting confirmed bookings
	@Query("""
			    SELECT b FROM Booking b
			    WHERE b.resource.id = :resourceId
			      AND b.status = 'CONFIRMED'
			      AND b.startTime < :end
			      AND b.endTime > :start
			""")
	List<Booking> findConflictingConfirmedBookings(@Param("resourceId") Long resourceId,
			@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

	// My Bookings (all statuses)
	List<Booking> findByUserIdOrderByStartTimeDesc(Long userId);

	// For cancel security
	Optional<Booking> findByIdAndUserId(Long bookingId, Long userId);

	@Query("""
			    SELECT b FROM Booking b
			    WHERE b.resource.id = :resourceId
			      AND b.status = 'CONFIRMED'
			      AND b.startTime >= :start
			      AND b.startTime < :end
			    ORDER BY b.startTime
			""")
	List<Booking> findConfirmedBookingsForMonth(Long resourceId, LocalDateTime start, LocalDateTime end);

	@Query("""
			    SELECT b FROM Booking b
			    WHERE b.status = :status
			      AND b.startTime >= :now
			    ORDER BY b.startTime ASC
			""")
	List<Booking> findUpcomingBookings(@Param("status") BookingStatus status, @Param("now") LocalDateTime now);

}
