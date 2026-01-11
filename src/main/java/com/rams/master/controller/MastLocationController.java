package com.rams.master.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rams.master.dto.MastLocationDto;
import com.rams.master.entity.MastLocation;
import com.rams.master.service.MastFloorService;
import com.rams.master.service.MastLocationService;
import com.rams.master.service.MastResourceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/masters/locations")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MastLocationController {

	private final MastLocationService locationService;
	private final MastFloorService floorService;
	private final MastResourceService mastResourceService;

	@GetMapping
	public String locations(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) Long editId, Model model) {

		Page<MastLocation> locationPage = locationService.getLocations(page, size);

		MastLocationDto dto = new MastLocationDto();
		boolean editMode = false;

		if (editId != null) {
			dto = locationService.getById(editId);
			long resourceCount = mastResourceService.countActiveByLocation(editId);

			model.addAttribute("resourceCount", resourceCount);
			editMode = true;
		}

		model.addAttribute("locationPage", locationPage);
		model.addAttribute("mastLocationDto", dto);
		model.addAttribute("floorList", floorService.getAllActive());
		model.addAttribute("editMode", editMode);

		model.addAttribute("contentFragment", "Masters/location-master");
		model.addAttribute("active", "masters");
		model.addAttribute("pageTitle", "Locations");

		return "layout";
	}

	@PostMapping("/save")
	public String saveLocation(@Valid @ModelAttribute("mastLocationDto") MastLocationDto dto, BindingResult br,
			Model model, RedirectAttributes ra) {

		if (br.hasErrors()) {
			model.addAttribute("locationPage", locationService.getLocations(0, 10));
			model.addAttribute("floorList", floorService.getAllActive());
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "Masters/location-master");
			model.addAttribute("active", "masters");
			model.addAttribute("pageTitle", "Locations");
			return "layout";
		}

		try {
			if (dto.getId() == null) {
				locationService.create(dto);
				ra.addFlashAttribute("successMessage", "Location saved successfully");
			} else {
				locationService.update(dto.getId(), dto);
				ra.addFlashAttribute("successMessage", "Location updated successfully");
			}
		} catch (IllegalArgumentException ex) {

			br.rejectValue("floorId", "duplicate", ex.getMessage());

			model.addAttribute("locationPage", locationService.getLocations(0, 10));
			model.addAttribute("floorList", floorService.getAllActive());
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "Masters/location-master");
			model.addAttribute("active", "masters");
			model.addAttribute("pageTitle", "Locations");
			return "layout";
		}

		return "redirect:/dashboard/masters/locations";
	}

	@GetMapping("/delete")
	public String deleteLocation(@RequestParam Long id, RedirectAttributes ra) {

	    try {
	        String result = locationService.delete(id);
	        ra.addFlashAttribute("successMessage", result);

	    } catch (IllegalStateException ex) {
	        // Business rule violation (resource exists)
	        ra.addFlashAttribute("errorMessage", ex.getMessage());

	    } catch (Exception ex) {
	        // Any unexpected issue
	        ra.addFlashAttribute("errorMessage", "Unable to delete location");
	    }

	    return "redirect:/dashboard/masters/locations";
	}

}
