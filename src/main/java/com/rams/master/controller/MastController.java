package com.rams.master.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class MastController {

	@GetMapping("/masters")
	public String bookResources(Model model) {
		model.addAttribute("contentFragment", "Masters/dashboard");
		model.addAttribute("active", "masters");
		return "layout";
	}

}
