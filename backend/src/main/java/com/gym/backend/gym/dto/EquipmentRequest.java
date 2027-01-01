package com.gym.backend.gym.dto;

import com.gym.backend.gym.EquipmentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull EquipmentCategory category,
        @PositiveOrZero int quantity
) {
}