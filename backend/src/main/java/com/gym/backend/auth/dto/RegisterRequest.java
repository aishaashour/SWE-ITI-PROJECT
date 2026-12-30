package com.gym.backend.auth.dto;

import com.gym.backend.user.Role;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 254, message = "Email must be at most 254 characters")
        String email,

        @NotBlank(message = "Phone is required")
        @Size(max = 30, message = "Phone must be at most 30 characters")
        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        @Pattern(regexp = "^\\S(?:.*\\S)?$", message = "Password must not start or end with whitespace")
        String password,

        @NotNull(message = "Role is required")
        Role role
) {
    public RegisterRequest {
        fullName = fullName != null ? fullName.strip() : null;
        email = email != null ? email.strip() : null;
        phone = phone != null ? phone.strip() : null;
    }

    // BCrypt accepts at most 72 bytes, which can be fewer than 72 characters.
    @AssertTrue(message = "Password must be at most 72 bytes")
    boolean isPasswordWithinLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Keeps the password out of logs.
    @Override
    public @NotNull String toString() {
        return "RegisterRequest[email=" + email + ", role=" + role + "]";
    }
}
