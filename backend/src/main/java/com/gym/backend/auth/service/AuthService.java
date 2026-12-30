package com.gym.backend.auth.service;

import com.gym.backend.auth.dto.AuthUserResponse;
import com.gym.backend.auth.dto.LoginRequest;
import com.gym.backend.auth.dto.LoginResponse;
import com.gym.backend.auth.exception.InvalidCredentialsException;
import com.gym.backend.security.JwtService;
import com.gym.backend.user.AccountStatus;
import com.gym.backend.user.User;
import com.gym.backend.user.UserRepository;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.email().strip().toLowerCase(Locale.ROOT);
        String rawPassword = request.password();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, rawPassword)
            );
        } catch (BadCredentialsException | DisabledException ex) {
            // Intentionally generic: do not reveal which field failed or whether account is disabled.
            throw new InvalidCredentialsException();
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        // Defensive guard in case authentication provider behavior changes.
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                new AuthUserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.getStatus())
        );
    }
}
