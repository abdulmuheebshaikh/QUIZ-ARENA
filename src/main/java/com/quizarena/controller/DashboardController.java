package com.quizarena.controller;

import com.quizarena.entity.User;
import com.quizarena.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.format.DateTimeFormatter;

@Controller
public class DashboardController {

    private static final DateTimeFormatter JOINED_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        User player = userRepository.findByEmail(email).orElse(null);

        model.addAttribute("authenticatedEmail", email);
        model.addAttribute(
                "username",
                player != null ? player.getUsername() : email
        );
        model.addAttribute(
                "fullName",
                player != null ? player.getFullName() : "Player"
        );
        model.addAttribute(
                "role",
                player != null ? player.getRole() : "PLAYER"
        );
        model.addAttribute(
                "joinedDate",
                player != null && player.getCreatedAt() != null
                        ? player.getCreatedAt().format(JOINED_DATE_FORMATTER)
                        : "—"
        );

        return "dashboard";
    }
}
