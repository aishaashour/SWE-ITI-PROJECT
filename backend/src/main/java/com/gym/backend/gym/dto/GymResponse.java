package com.gym.backend.gym.dto;

import com.gym.backend.gym.Gym;
import com.gym.backend.gym.GymStatus;

public record GymResponse(
        Long id,
        String name,
        String location,
        String contactPhone,
        String contactEmail,
        GymStatus status
) {
    public static GymResponse from(Gym gym) {
        return new GymResponse(
                gym.getId(),
                gym.getName(),
                gym.getLocation(),
                gym.getContactPhone(),
                gym.getContactEmail(),
                gym.getStatus()
        );
    }
}