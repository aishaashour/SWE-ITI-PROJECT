package com.gym.backend.auth.dto;

import com.gym.backend.user.AccountStatus;
import com.gym.backend.user.Role;

public record AuthUserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        AccountStatus status
) {
}
