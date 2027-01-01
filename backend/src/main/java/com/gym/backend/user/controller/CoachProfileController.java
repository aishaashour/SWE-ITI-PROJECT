package com.gym.backend.user.controller;

import com.gym.backend.user.dto.CoachProfileRequest;
import com.gym.backend.user.dto.CoachProfileResponse;
import com.gym.backend.user.service.CoachProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coaches/me")
public class CoachProfileController {

    private final CoachProfileService coachProfileService;

    public CoachProfileController(CoachProfileService coachProfileService) {
        this.coachProfileService = coachProfileService;
    }

    @GetMapping
    public CoachProfileResponse getProfile(@AuthenticationPrincipal Jwt jwt) {
        return coachProfileService.getProfile(jwt.getClaimAsString("email"));
    }

    @PutMapping
    public CoachProfileResponse updateProfile(@AuthenticationPrincipal Jwt jwt,
                                              @Valid @RequestBody CoachProfileRequest request) {
        return coachProfileService.updateProfile(jwt.getClaimAsString("email"), request);
    }
}