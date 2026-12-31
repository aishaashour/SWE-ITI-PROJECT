package com.gym.backend.gym.controller;

import com.gym.backend.gym.dto.GymCreateRequest;
import com.gym.backend.gym.dto.GymResponse;
import com.gym.backend.gym.service.GymService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import com.gym.backend.gym.dto.GymUpdateRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/gyms")
public class GymController {

    private final GymService gymService;

    public GymController(GymService gymService) {
        this.gymService = gymService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GymResponse createGym(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GymCreateRequest request
    ) {
        return GymResponse.from(gymService.createGym(jwt.getClaimAsString("email"), request));
    }

    @PutMapping("/{gymId}")
    public GymResponse updateGym(
            @PathVariable Long gymId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody GymUpdateRequest request
    ) {
        return GymResponse.from(
                gymService.updateGym(jwt.getClaimAsString("email"), gymId, request)
        );
    }

}