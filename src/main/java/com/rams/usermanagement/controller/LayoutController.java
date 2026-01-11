package com.rams.usermanagement.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dashboard")
@PreAuthorize("hasAnyRole('ADMIN','USER')")
@RequiredArgsConstructor
public class LayoutController {
	@GetMapping
	public String home(Model model) {
		model.addAttribute("contentFragment", "dashboard/home");
		model.addAttribute("active", "home");
		return "layout";
	}

	@GetMapping("/book-resources")
	public String bookResources(Model model) {
		model.addAttribute("contentFragment", "BookResources/book-resources");
		model.addAttribute("active", "bookresources");
		return "layout";
	}

}
