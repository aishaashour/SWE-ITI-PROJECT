package com.gym.backend.gym;

import com.gym.backend.user.Administrator;
import com.gym.backend.user.Coach;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "gyms")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Gym {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    @Setter
    private String name;

    @Column(nullable = false)
    @Setter
    private String location;

    @Column(name = "contact_phone", nullable = false, length = 30)
    @Setter
    private String contactPhone;

    @Column(name = "contact_email", nullable = false, length = 254)
    @Setter
    private String contactEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter
    private GymStatus status;

    @ManyToMany
    @JoinTable(name = "gym_administrators",
            joinColumns = @JoinColumn(name = "gym_id"),
            inverseJoinColumns = @JoinColumn(name = "administrator_id"))
    private Set<Administrator> administrators = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "gym_coaches",
            joinColumns = @JoinColumn(name = "gym_id"),
            inverseJoinColumns = @JoinColumn(name = "coach_id"))
    private Set<Coach> coaches = new HashSet<>();

    public Gym(String name, String location, String contactPhone, String contactEmail, Administrator creator) {
        this.name = name;
        this.location = location;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.status = GymStatus.ACTIVE;
        this.administrators.add(creator);
    }
}
