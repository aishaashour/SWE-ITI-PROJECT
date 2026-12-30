package com.gym.backend.auth.service;

import com.gym.backend.auth.dto.RegisterRequest;
import com.gym.backend.auth.dto.RegisterResponse;
import com.gym.backend.auth.exception.DuplicateEmailException;
import com.gym.backend.user.Administrator;
import com.gym.backend.user.Client;
import com.gym.backend.user.Coach;
import com.gym.backend.user.Role;
import com.gym.backend.user.User;
import com.gym.backend.user.UserRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = createUserForRole(request, normalizedEmail, passwordHash);

        try {
            User saved = userRepository.saveAndFlush(user);
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            // Handles the race where two requests pass the existence check at the same time.
            throw new DuplicateEmailException(normalizedEmail);
        }
    }

    private User createUserForRole(RegisterRequest request, String normalizedEmail, String passwordHash) {
        String fullName = request.fullName().trim();
        String phone = request.phone().trim();
        Role role = request.role();

        return switch (role) {
            case CLIENT -> new Client(fullName, normalizedEmail, passwordHash, phone);
            case COACH -> new Coach(fullName, normalizedEmail, passwordHash, phone);
            case ADMIN -> new Administrator(fullName, normalizedEmail, passwordHash, phone);
        };
    }

    private RegisterResponse toResponse(User user) {
        return new RegisterResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getStatus()
        );
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
