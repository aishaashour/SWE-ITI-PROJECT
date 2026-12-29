package com.gym.backend.user;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "administrators")
@DiscriminatorValue("ADMIN")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Administrator extends User {

    public Administrator(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}
