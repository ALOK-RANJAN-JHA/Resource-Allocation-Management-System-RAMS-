package com.rams.booking.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rams.booking.dto.CalendarDayDto;
import com.rams.booking.dto.CreateBookingDto;
import com.rams.booking.entity.Booking;
import com.rams.booking.service.BookingService;
import com.rams.enums.BookingStatus;
import com.rams.master.entity.MastResource;
import com.rams.master.service.MastResourceService;
import com.rams.util.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/resources")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','USER')")
public class ResourceBookingController {

	private final MastResourceService resourceService;
	private final BookingService bookingService;
	private final SecurityUtil securityUtil;

	@GetMapping("/{id}/bookings")
	public String viewBookings(@PathVariable Long id, @RequestParam(required = false) Integer year,
			@RequestParam(required = false) Integer month, Model model) {

		MastResource resource = resourceService.getById(id);

		YearMonth yearMonth = (year != null && month != null) ? YearMonth.of(year, month) : YearMonth.now();

		Map<LocalDate, List<Booking>> bookingMap = bookingService.getMonthlyBookings(id, yearMonth);

		LocalDate start = yearMonth.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

		LocalDate end = yearMonth.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));

		List<CalendarDayDto> calendarDays = new ArrayList<>();

		for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
			calendarDays.add(
					new CalendarDayDto(d, d.getMonth() == yearMonth.getMonth(), bookingMap.getOrDefault(d, List.of())));
		}

		model.addAttribute("resource", resource);
		model.addAttribute("yearMonth", yearMonth);
		model.addAttribute("calendarDays", calendarDays);
		model.addAttribute("currentUserId", securityUtil.getCurrentUserId());
		model.addAttribute("now", java.time.LocalDateTime.now());

		model.addAttribute("createBookingDto", new CreateBookingDto());

		model.addAttribute("contentFragment", "Booking/resource-bookings");
		model.addAttribute("pageTitle", "Resource Booking");
		model.addAttribute("active", "resources");

		return "layout";
	}

	@PostMapping("/{id}/bookings")
	public String createBooking(@PathVariable Long id, @ModelAttribute("createBookingDto") CreateBookingDto dto,
			BindingResult bindingResult, RedirectAttributes redirectAttributes) {

		dto.setResourceId(id);

		try {
			Booking booking = bookingService.createBooking(dto, securityUtil.getCurrentUserId());

			if (booking.getStatus() == BookingStatus.REQUESTED) {
				redirectAttributes.addFlashAttribute("success", "Request sent for approval");
			} else {
				redirectAttributes.addFlashAttribute("success", "Booking confirmed successfully");
			}

		} catch (Exception ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard/resources/" + id + "/bookings";
	}

}
