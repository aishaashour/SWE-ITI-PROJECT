package com.gym.backend.gym.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GymCreateRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 255) String location,
        @NotBlank @Size(max = 30) String contactPhone,
        @NotBlank @Email @Size(max = 254) String contactEmail,
        @Valid List<OperatingHoursRequest> operatingHours,
        @Valid List<EquipmentRequest> equipment
) {
    public GymCreateRequest {
        name = name != null ? name.strip() : null;
        location = location != null ? location.strip() : null;
        contactPhone = contactPhone != null ? contactPhone.strip() : null;
        contactEmail = contactEmail != null ? contactEmail.strip() : null;
        operatingHours = operatingHours != null ? List.copyOf(operatingHours) : List.of();
        equipment = equipment != null ? List.copyOf(equipment) : List.of();
    }
}