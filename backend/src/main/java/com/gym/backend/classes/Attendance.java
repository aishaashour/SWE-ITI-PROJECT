package com.gym.backend.classes;

import com.gym.backend.membership.Membership;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", updatable = false)
    private Membership membership;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", updatable = false)
    private GymClass gymClass;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AttendanceType type;

    @Column(name = "check_in_at", nullable = false)
    private Instant checkInAt;

    private Attendance(Membership membership, GymClass gymClass, AttendanceType type) {
        this.membership = membership;
        this.gymClass = gymClass;
        this.type = type;
        this.checkInAt = Instant.now();
    }

    public static Attendance gymVisit(Membership membership) {
        return new Attendance(membership, null, AttendanceType.GYM);
    }

    public static Attendance classCheckIn(Membership membership, GymClass gymClass) {
        return new Attendance(membership, gymClass, AttendanceType.CLASS);
    }
}
