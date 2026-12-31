package com.gym.backend.user.controller;

import com.gym.backend.user.dto.ClientProfileRequest;
import com.gym.backend.user.dto.ClientProfileResponse;
import com.gym.backend.user.service.ClientProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clients/me")
public class ClientProfileController {

    private final ClientProfileService clientProfileService;

    public ClientProfileController(ClientProfileService clientProfileService) {
        this.clientProfileService = clientProfileService;
    }

    @GetMapping
    public ClientProfileResponse getProfile(@AuthenticationPrincipal Jwt jwt) {
        return clientProfileService.getProfile(jwt.getClaimAsString("email"));
    }

    @PutMapping
    public ClientProfileResponse updateProfile(@AuthenticationPrincipal Jwt jwt,
                                               @Valid @RequestBody ClientProfileRequest request) {
        return clientProfileService.updateProfile(jwt.getClaimAsString("email"), request);
    }
}