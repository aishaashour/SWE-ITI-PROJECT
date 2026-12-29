package com.gym.backend.user;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.EnumSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "coaches")
@DiscriminatorValue("COACH")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coach extends User {

    @Column(columnDefinition = "text")
    @Setter
    private String bio;

    @ElementCollection
    @CollectionTable(name = "coach_specializations", joinColumns = @JoinColumn(name = "coach_id"))
    @Column(name = "specialization", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private Set<Specialization> specializations = EnumSet.noneOf(Specialization.class);

    public Coach(String fullName, String email, String passwordHash, String phone) {
        super(fullName, email, passwordHash, phone);
    }

    @Override
    public Role getRole() {
        return Role.COACH;
    }
}
