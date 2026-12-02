
package com.quizarena.controller;

import com.quizarena.dto.RegisterRequest;
import com.quizarena.service.UserService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Locale;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Open registration page
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    // Process registration form
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerRequest")
            RegisterRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        // Check password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }

        try {
            userService.registerUser(
                request.getFullName().trim(),
                request.getUsername().trim(),
                request.getEmail().trim().toLowerCase(Locale.ROOT),
                request.getPassword()
            );

            return "redirect:/login?registered";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    // Open login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
