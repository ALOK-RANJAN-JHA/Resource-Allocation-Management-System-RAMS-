package com.rams.booking.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rams.booking.service.BookingService;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/my-bookings")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','USER')")
public class MyBookingController {

	private final BookingService bookingService;
	private final SecurityUtil securityUtil;

	// My Bookings page
	@GetMapping
	public String myBookings(Model model) {

		Long userId = securityUtil.getCurrentUserId();

		model.addAttribute("bookings", bookingService.getBookingsForUser(userId));

		model.addAttribute("contentFragment", "Booking/my-bookings");
		model.addAttribute("active", "myBookings");
		model.addAttribute("pageTitle", "My Bookings");

		return "layout";
	}

	// Cancel booking
	@PostMapping("/{id}/cancel")
	public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		try {
			bookingService.cancelBooking(id, securityUtil.getCurrentUserId());
			redirectAttributes.addFlashAttribute("success", "Booking cancelled successfully");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/dashboard/my-bookings";
	}
}
