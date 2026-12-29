package com.gym.backend.user;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clients")
@DiscriminatorValue("CLIENT")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Client extends User {

    @Column(name = "date_of_birth")
    @Setter
    private LocalDate dateOfBirth;

    @Column(name = "height_cm")
    @Setter
    private Double heightCm;

    @Column(name = "weight_kg")
    @Setter
    private Double weightKg;

    @Column(name = "fitness_goals", columnDefinition = "text")
    @Setter
    private String fitnessGoals;

    public Client(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
    }

    @Override
    public Role getRole() {
        return Role.CLIENT;
    }
}
