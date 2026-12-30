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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = createUserForRole(request, email, passwordHash);
        return toResponse(userRepository.save(user));
    }

    private User createUserForRole(RegisterRequest request, String email, String passwordHash) {
        String fullName = request.fullName();
        String phone = request.phone();
        Role role = request.role();

        return switch (role) {
            case CLIENT -> new Client(fullName, email, passwordHash, phone);
            case COACH -> new Coach(fullName, email, passwordHash, phone);
            case ADMIN -> new Administrator(fullName, email, passwordHash, phone);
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
}
