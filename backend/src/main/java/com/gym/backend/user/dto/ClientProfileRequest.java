package com.gym.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ClientProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @NotBlank(message = "Phone is required")
        @Size(max = 30, message = "Phone must be at most 30 characters")
        String phone,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Positive(message = "Height must be greater than zero")
        Double heightCm,

        @Positive(message = "Weight must be greater than zero")
        Double weightKg,

        @Size(max = 2000, message = "Fitness goals must be at most 2000 characters")
        String fitnessGoals
) {
}