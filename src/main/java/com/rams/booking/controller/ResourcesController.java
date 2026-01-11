package com.rams.booking.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.rams.enums.Status;
import com.rams.master.entity.MastResource;
import com.rams.master.service.MastFloorService;

import com.rams.master.service.MastResourceService;
import com.rams.master.service.MastResourceTypeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard")
@PreAuthorize("hasAnyRole('ADMIN','USER')")
@RequiredArgsConstructor
public class ResourcesController {

	private final MastResourceService resourceService;
	private final MastResourceTypeService resourceTypeService;
	private final MastFloorService floorService;

	@GetMapping("/resources")
	public String resources(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,

			@RequestParam(required = false) Status status, @RequestParam(required = false) Long resourceTypeId,
			@RequestParam(required = false) Long floorId,

			Model model) {

		Page<MastResource> resourcePage = resourceService.filterForBooking(status, resourceTypeId, floorId, page, size);

		// dropdown data
		model.addAttribute("resourceTypeList", resourceTypeService.getAllActive());

		model.addAttribute("floorList", floorService.getAllActive());

		// keep selected values
		model.addAttribute("status", status);
		model.addAttribute("resourceTypeId", resourceTypeId);
		model.addAttribute("floorId", floorId);

		model.addAttribute("resourcePage", resourcePage);
		model.addAttribute("contentFragment", "Booking/resources");
		model.addAttribute("active", "resources");
		model.addAttribute("pageTitle", "Resources");

		return "layout";
	}
}
