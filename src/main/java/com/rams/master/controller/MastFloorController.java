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

import com.rams.master.dto.MastFloorDto;
import com.rams.master.entity.MastFloor;
import com.rams.master.service.MastFloorService;
import com.rams.master.service.MastLocationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/masters/floors")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MastFloorController {

	private final MastFloorService mastFloorService;
	private final MastLocationService locationService;

	@GetMapping
	public String listFloors(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) Long editId, Model model) {

		Page<MastFloor> floorPage = mastFloorService.getFloors(page, size);

		MastFloorDto mastFloorDto = new MastFloorDto();
		boolean editMode = false;

		if (editId != null) {

			MastFloor floor = mastFloorService.getById(editId);

			mastFloorDto.setId(floor.getId());
			mastFloorDto.setName(floor.getName());
			mastFloorDto.setDescription(floor.getDescription());
			mastFloorDto.setStatus(floor.getStatus());

			long locationCount = locationService.countActiveByFloor(editId);

			model.addAttribute("locationCount", locationCount);
			editMode = true;
		}

		model.addAttribute("floorPage", floorPage);
		model.addAttribute("mastFloorDto", mastFloorDto);
		model.addAttribute("editMode", editMode);

		model.addAttribute("contentFragment", "Masters/Floor-master");
		model.addAttribute("active", "masters");
		model.addAttribute("pageTitle", "Floors");

		return "layout";
	}

	/* ---------- SAVE (ADD / UPDATE) ---------- */

	@PostMapping("/save")
	public String saveFloor(@Valid @ModelAttribute("mastFloorDto") MastFloorDto dto, BindingResult br, Model model,
			RedirectAttributes ra) {

		if (br.hasErrors()) {

			model.addAttribute("floorPage", mastFloorService.getFloors(0, 10));
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "Masters/Floor-master");
			model.addAttribute("active", "masters");
			model.addAttribute("pageTitle", "Floors");

			return "layout";
		}

		// Save
		if (dto.getId() == null) {
			mastFloorService.create(dto);
			ra.addFlashAttribute("successMessage", "Floor saved successfully");
		} else {
			mastFloorService.update(dto.getId(), dto);
			ra.addFlashAttribute("successMessage", "Floor updated successfully");
		}

		return "redirect:/dashboard/masters/floors";
	}

	/* ---------- DELETE ---------- */

	@GetMapping("/delete")
	public String deleteFloor(@RequestParam Long id, RedirectAttributes ra) {
		try {
			String result = mastFloorService.delete(id);
			// if(){} if required to check the result
			ra.addFlashAttribute("successMessage", result);
		} catch (Exception ex) {
			ra.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/dashboard/masters/floors";
	}
}
