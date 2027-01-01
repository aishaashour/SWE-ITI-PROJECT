package com.gym.backend.gym.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GymUpdateRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 255) String location,
        @NotBlank @Size(max = 30) String contactPhone,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @NotNull @Valid List<OperatingHoursRequest> operatingHours,
        @NotNull @Valid List<EquipmentRequest> equipment
) {
}