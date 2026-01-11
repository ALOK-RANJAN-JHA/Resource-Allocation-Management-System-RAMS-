package com.rams.usermanagement.controller;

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

import com.rams.usermanagement.dto.UserDto;
import com.rams.usermanagement.entity.User;
import com.rams.usermanagement.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard/user-list")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	/* ================= LIST + FORM ================= */

	@GetMapping
	public String users(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) Long editId, Model model) {

		Page<User> usersPage = userService.getUsers(page, size);

		UserDto dto = new UserDto();
		boolean editMode = false;

		if (editId != null) {
			User user = userService.getById(editId);

			dto.setId(user.getId());
			dto.setFullName(user.getFullName());
			dto.setEmail(user.getEmail());
			dto.setMobileNumber(user.getMobileNumber());
			dto.setPosition(user.getPosition());
			dto.setRole(user.getRole());

			editMode = true;
		}

		model.addAttribute("usersPage", usersPage);
		model.addAttribute("userDto", dto);
		model.addAttribute("editMode", editMode);

		model.addAttribute("contentFragment", "UserList/user-master");
		model.addAttribute("active", "userlist");
		model.addAttribute("pageTitle", "Users");

		return "layout";
	}

	/* ================= SAVE (CREATE + UPDATE) ================= */

	@PostMapping("/save")
	public String saveUser(@Valid @ModelAttribute("userDto") UserDto dto, BindingResult br, Model model,
			RedirectAttributes ra) {

		if (dto.getId() == null) {
			if (dto.getPassword() == null || dto.getPassword().isBlank()) {
				br.rejectValue("password", "password.required", "Password is required");
			}
		}
		if (br.hasErrors()) {
			model.addAttribute("usersPage", userService.getUsers(0, 10));
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "UserList/user-master");
			model.addAttribute("active", "userlist");
			model.addAttribute("pageTitle", "Users");
			return "layout";
		}

		try {
			if (dto.getId() == null) {
				userService.create(dto);
				ra.addFlashAttribute("successMessage", "User created successfully");
			} else {
				userService.update(dto.getId(), dto);
				ra.addFlashAttribute("successMessage", "User updated successfully");
			}
		} catch (Exception ex) {

			model.addAttribute("usersPage", userService.getUsers(0, 10));
			model.addAttribute("errorMessage", ex.getMessage());
			model.addAttribute("editMode", dto.getId() != null);
			model.addAttribute("contentFragment", "UserList/user-master");
			model.addAttribute("active", "userlist");
			model.addAttribute("pageTitle", "Users");
			return "layout";
		}

		return "redirect:/dashboard/user-list";
	}

	/* ================= DELETE ================= */

	@GetMapping("/delete")
	public String deleteUser(@RequestParam Long id, RedirectAttributes ra) {

		try {
			userService.delete(id);
			ra.addFlashAttribute("successMessage", "User deleted successfully");
		} catch (Exception ex) {
			ra.addFlashAttribute("errorMessage", ex.getMessage());
		}

		return "redirect:/dashboard/user-list";
	}
}
