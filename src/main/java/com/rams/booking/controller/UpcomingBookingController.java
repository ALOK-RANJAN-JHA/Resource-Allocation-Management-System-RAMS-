package com.rams.booking.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rams.booking.service.BookingService;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UpcomingBookingController {
	private final BookingService bookingService;
	private final SecurityUtil securityUtil;

	@GetMapping("/dashboard/upcoming-bookings")
	public String upcomingBookings(Model model) {

		model.addAttribute("bookings", bookingService.getUpcomingBookings());

		model.addAttribute("contentFragment", "Booking/upcoming-bookings");
		model.addAttribute("pageTitle", "Upcoming Bookings");
		model.addAttribute("active", "upcomingBookings");

		return "layout";
	}

	@PostMapping("/dashboard/upcoming-bookings/{id}/cancel")
	public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		try {
			bookingService.cancelBooking(id, securityUtil.getCurrentUserId());
			redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/dashboard/upcoming-bookings";
	}
}
