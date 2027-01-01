package com.gym.backend.membership.dto;

import com.gym.backend.membership.SubscriptionPlan;
import java.math.BigDecimal;

public record SubscriptionPlanResponse(
        Long id, String name, int durationDays, BigDecimal price, boolean active
) {
    public static SubscriptionPlanResponse from(SubscriptionPlan plan) {
        return new SubscriptionPlanResponse(plan.getId(), plan.getName(), plan.getDurationDays(),
                plan.getPrice(), plan.isActive());
    }
}