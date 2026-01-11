package com.rams.master.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.rams.master.dto.MastResourceDto;
import com.rams.master.entity.MastResource;
import com.rams.master.service.MastLocationService;
import com.rams.master.service.MastResourceService;
import com.rams.master.service.MastResourceTypeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/masters/resources")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MastResourceController {

	private final MastResourceService resourceService;
	private final MastLocationService locationService;
	private final MastResourceTypeService resourceTypeService;

	/* ================= LIST + FORM ================= */

	@GetMapping
	public String resources(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) Long editId, Model model) {

		Page<MastResource> resourcePage = resourceService.getResources(page, size);

		MastResourceDto dto = new MastResourceDto();
		boolean editMode = false;

		if (editId != null) {
			MastResource resource = resourceService.getById(editId);

			dto.setId(resource.getId());
			dto.setLocationId(resource.getMastLocation().getId());
			dto.setResourceTypeId(resource.getResourceType().getId());
			dto.setDescription(resource.getDescription());
			dto.setStatus(resource.getStatus());

			editMode = true;
		}

		model.addAttribute("resourcePage", resourcePage);
		model.addAttribute("mastResourceDto", dto);
		model.addAttribute("locationList", locationService.getAllActive());
		model.addAttribute("resourceTypeList", resourceTypeService.getAllActive());
		model.addAttribute("editMode", editMode);

		model.addAttribute("contentFragment", "Masters/resource-master");
		model.addAttribute("active", "masters");
		model.addAttribute("pageTitle", "Resources");

		return "layout";
	}

	/* ================= SAVE (CREATE / UPDATE) ================= */

	@PostMapping("/save")
	public String save(@Valid @ModelAttribute("mastResourceDto") MastResourceDto dto, BindingResult br, Model model,
			RedirectAttributes ra) {

		if (br.hasErrors()) {
			model.addAttribute("resourcePage", resourceService.getResources(0, 10));
			model.addAttribute("locationList", locationService.getAllActive());
			model.addAttribute("resourceTypeList", resourceTypeService.getAllActive());
			model.addAttribute("editMode", dto.getId() != null);

			model.addAttribute("contentFragment", "Masters/resource-master");
			model.addAttribute("active", "masters");
			model.addAttribute("pageTitle", "Resources");

			return "layout";
		}

		try {
			if (dto.getId() == null) {
				resourceService.create(dto);
				ra.addFlashAttribute("successMessage", "Resource saved successfully");
			} else {
				resourceService.update(dto.getId(), dto);
				ra.addFlashAttribute("successMessage", "Resource updated successfully");
			}
		} catch (Exception ex) {
			ra.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard/masters/resources";
	}

	/* ================= DELETE ================= */

	@GetMapping("/delete")
	public String delete(@RequestParam Long id, RedirectAttributes ra) {

		try {
			String result = resourceService.delete(id);
			ra.addFlashAttribute("successMessage", result);
		} catch (Exception ex) {
			ra.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard/masters/resources";
	}
}
