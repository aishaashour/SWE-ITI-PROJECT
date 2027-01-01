package com.gym.backend.membership.controller;

import com.gym.backend.membership.dto.PlanStatusRequest;
import com.gym.backend.membership.dto.SubscriptionPlanRequest;
import com.gym.backend.membership.dto.SubscriptionPlanResponse;
import com.gym.backend.membership.service.SubscriptionPlanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gyms/{gymId}/subscription-plans")
public class SubscriptionPlanController {

    private final SubscriptionPlanService planService;

    public SubscriptionPlanController(SubscriptionPlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<SubscriptionPlanResponse> list(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable("gymId") Long gymId) {
        return planService.list(jwt.getClaimAsString("email"), gymId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionPlanResponse create(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable("gymId") Long gymId,
                                           @Valid @RequestBody SubscriptionPlanRequest request) {
        return planService.create(jwt.getClaimAsString("email"), gymId, request);
    }

    @PutMapping("/{planId}")
    public SubscriptionPlanResponse update(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable("gymId") Long gymId,
                                           @PathVariable("planId") Long planId,
                                           @Valid @RequestBody SubscriptionPlanRequest request) {
        return planService.update(jwt.getClaimAsString("email"), gymId, planId, request);
    }

    @PatchMapping("/{planId}/status")
    public SubscriptionPlanResponse setActive(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable("gymId") Long gymId,
                                              @PathVariable("planId") Long planId,
                                              @Valid @RequestBody PlanStatusRequest request) {
        return planService.setActive(jwt.getClaimAsString("email"), gymId, planId, request.active());
    }
}