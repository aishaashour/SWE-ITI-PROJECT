package com.gym.backend.auth.controller;

import com.gym.backend.auth.dto.ChangePasswordRequest;
import com.gym.backend.auth.dto.ForgotPasswordRequest;
import com.gym.backend.auth.dto.LoginRequest;
import com.gym.backend.auth.dto.LoginResponse;
import com.gym.backend.auth.dto.MessageResponse;
import com.gym.backend.auth.dto.RegisterRequest;
import com.gym.backend.auth.dto.RegisterResponse;
import com.gym.backend.auth.dto.ResetPasswordRequest;
import com.gym.backend.auth.service.AuthService;
import com.gym.backend.auth.service.PasswordService;
import com.gym.backend.auth.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegistrationService registrationService;
    private final AuthService authService;
    private final PasswordService passwordService;

    public AuthController(RegistrationService registrationService, AuthService authService, PasswordService passwordService) {
        this.registrationService = registrationService;
        this.authService = authService;
        this.passwordService = passwordService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = registrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout() {
        // Stateless JWT: client logs out by discarding the token.
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    @PostMapping("/password/change")
    public ResponseEntity<MessageResponse> changePassword(@AuthenticationPrincipal Jwt jwt,
                                                          @Valid @RequestBody ChangePasswordRequest request) {
        String email = jwt.getClaimAsString("email");
        return ResponseEntity.ok(passwordService.changePassword(email, request));
    }

    @PostMapping("/password/forgot")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(passwordService.forgotPassword(request));
    }

    @PostMapping("/password/reset")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(passwordService.resetPassword(request));
    }
}
