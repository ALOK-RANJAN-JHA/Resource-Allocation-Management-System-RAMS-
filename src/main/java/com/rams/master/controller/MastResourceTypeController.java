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

import com.rams.master.dto.MastResourceTypeDto;
import com.rams.master.entity.MastResourceType;
import com.rams.master.service.MastResourceService;
import com.rams.master.service.MastResourceTypeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/masters/resource-types")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MastResourceTypeController {

	private final MastResourceTypeService service;
	private final MastResourceService mastResourceService;

	@GetMapping
	public String list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) Long editId, Model model) {

		Page<MastResourceType> typePage = service.getTypes(page, size);

		MastResourceTypeDto dto = new MastResourceTypeDto();
		boolean editMode = false;

		if (editId != null) {
			MastResourceType type = service.getById(editId);
			dto.setId(type.getId());
			dto.setName(type.getName());
			dto.setDescription(type.getDescription());
			dto.setStatus(type.getStatus());
			long resourceCount = mastResourceService.countActiveByResourceType(editId);

			model.addAttribute("resourceCount", resourceCount);
			editMode = true;
		}

		model.addAttribute("typePage", typePage);
		model.addAttribute("mastResourceTypeDto", dto);
		model.addAttribute("editMode", editMode);

		model.addAttribute("contentFragment", "Masters/resource-type-master");
		model.addAttribute("active", "masters");
		model.addAttribute("pageTitle", "Resource Types");

		return "layout";
	}

	@PostMapping("/save")
	public String save(@Valid @ModelAttribute("mastResourceTypeDto") MastResourceTypeDto dto, BindingResult br,
			Model model, RedirectAttributes ra) {
		if (br.hasErrors()) {
			model.addAttribute("typePage", service.getTypes(0, 10));
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "Masters/resource-type-master");
			model.addAttribute("active", "masters");
			return "layout";
		}
		if (dto.getId() == null) {
			try {
				String result = service.create(dto);
				ra.addFlashAttribute("successMessage", result);
			} catch (Exception e) {
				ra.addFlashAttribute("errorMessage", e.getMessage());
			}
		} else {
			try {
				String result = service.update(dto.getId(), dto);

				ra.addFlashAttribute("successMessage", result);
			} catch (Exception e) {
				ra.addFlashAttribute("errorMessage", e.getMessage());
			}
		}

		return "redirect:/dashboard/masters/resource-types";
	}

	@GetMapping("/delete")
	public String delete(@RequestParam Long id, RedirectAttributes ra) {
		try {
			String result = service.delete(id);
			ra.addFlashAttribute("successMessage", result);
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", e.getMessage());
		}

		return "redirect:/dashboard/masters/resource-types";
	}
}
