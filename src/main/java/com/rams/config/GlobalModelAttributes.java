package com.rams.config;

import com.rams.usermanagement.entity.User;
import com.rams.usermanagement.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Optional;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    @ModelAttribute
    public void addCommonAttributes(Principal principal, Model model) {

        if (principal == null) {
            model.addAttribute("username", "Guest");
            return;
        }

        String email = principal.getName(); // email = username

        Optional<User> userOpt = userRepository.findByEmailAndDeletedFalse(email);

        if (userOpt.isPresent()) {
            model.addAttribute("username", userOpt.get().getFullName());
        } else {
            model.addAttribute("username", "Guest");
        }
    }
}
