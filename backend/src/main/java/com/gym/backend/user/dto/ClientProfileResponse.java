package com.gym.backend.user.dto;

import com.gym.backend.user.Client;
import java.time.LocalDate;

public record ClientProfileResponse(
        String fullName, String email, String phone, LocalDate dateOfBirth,
        Double heightCm, Double weightKg, String fitnessGoals
) {
    public static ClientProfileResponse from(Client client) {
        return new ClientProfileResponse(client.getFullName(), client.getEmail(), client.getPhone(),
                client.getDateOfBirth(), client.getHeightCm(), client.getWeightKg(), client.getFitnessGoals());
    }
}
