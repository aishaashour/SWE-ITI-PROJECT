package com.gym.backend.user.dto;

import com.gym.backend.user.Coach;
import com.gym.backend.user.Specialization;
import java.util.Set;

public record CoachProfileResponse(
        String fullName, String email, String phone, String bio, Set<Specialization> specializations
) {
    public static CoachProfileResponse from(Coach coach) {
        // Copied while the transaction is open, because the collection is loaded lazily.
        return new CoachProfileResponse(coach.getFullName(), coach.getEmail(), coach.getPhone(),
                coach.getBio(), Set.copyOf(coach.getSpecializations()));
    }
}