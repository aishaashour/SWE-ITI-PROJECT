package com.gym.backend.auth.dto;

import com.gym.backend.user.AccountStatus;
import com.gym.backend.user.Role;

public record RegisterResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role,
        AccountStatus status
) {
}
