package com.gym.backend.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CoachProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @NotBlank(message = "Phone is required")
        @Size(max = 30, message = "Phone must be at most 30 characters")
        String phone,

        @Size(max = 2000, message = "Bio must be at most 2000 characters")
        String bio,

        @NotEmpty(message = "At least one specialization is required")
        Set<@NotNull @Pattern(
                regexp = "STRENGTH|BODYBUILDING|CARDIO|CROSSFIT|YOGA|PILATES|BOXING|REHAB|OTHER",
                message = "Must be one of STRENGTH, BODYBUILDING, CARDIO, CROSSFIT, YOGA, PILATES, BOXING, REHAB, OTHER")
                String> specializations
) {
}