package com.gym.backend.membership.dto;

import jakarta.validation.constraints.NotNull;

public record PlanStatusRequest(
        @NotNull(message = "Active is required")
        Boolean active
) {
}