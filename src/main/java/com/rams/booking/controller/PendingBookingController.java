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
@RequestMapping("/dashboard/pending-request")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PendingBookingController {

	private final BookingService bookingService;
	private final SecurityUtil securityUtil;

	// Pending approval page
	@GetMapping
	public String pendingBookings(Model model) {

		model.addAttribute("bookings", bookingService.getPendingBookings());

		model.addAttribute("contentFragment", "Booking/pending-bookings");

		model.addAttribute("active", "pendingRequests");
		model.addAttribute("pageTitle", "Pending Booking Requests");

		return "layout";
	}

	@PostMapping("/{id}/approve")
	public String approveBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		bookingService.approveBooking(id, securityUtil.getCurrentUserId());

		redirectAttributes.addFlashAttribute("success", "Booking approved successfully");

		return "redirect:/dashboard/pending-request";
	}

	@PostMapping("/{id}/reject")
	public String rejectBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		bookingService.rejectBooking(id, securityUtil.getCurrentUserId());

		redirectAttributes.addFlashAttribute("success", "Booking rejected successfully");

		return "redirect:/dashboard/pending-request";
	}
}
