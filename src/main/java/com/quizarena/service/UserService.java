
package com.quizarena.service;

import com.quizarena.entity.User;
import com.quizarena.repository.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(
            String fullName,
            String username,
            String email,
            String password) {

        String normalizedFullName = fullName == null ? "" : fullName.trim();
        String normalizedUsername = username == null ? "" : username.trim();
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (normalizedFullName.isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (normalizedUsername.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                "Email is already registered.");
        }

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException(
                "Username is already taken.");
        }

        User user = new User();

        user.setFullName(normalizedFullName);
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);

        // Encrypt password before saving
        user.setPassword(passwordEncoder.encode(password));

        user.setRole("PLAYER");

        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw mapConstraintViolation(ex);
        }
    }

    private IllegalArgumentException mapConstraintViolation(
            DataIntegrityViolationException ex) {

        Throwable rootCause = ex.getMostSpecificCause();
        String message = rootCause != null && rootCause.getMessage() != null
                ? rootCause.getMessage().toLowerCase(Locale.ROOT)
                : "";

        if (message.contains("uk_users_email") || message.contains("email")) {
            return new IllegalArgumentException(
                "Email is already registered.", ex);
        }

        if (message.contains("uk_users_username") || message.contains("username")) {
            return new IllegalArgumentException(
                "Username is already taken.", ex);
        }

        return new IllegalArgumentException(
            "An account with these details already exists.", ex);
    }
}
