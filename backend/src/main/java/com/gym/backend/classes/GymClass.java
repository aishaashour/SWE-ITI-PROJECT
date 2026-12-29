package com.gym.backend.classes;

import com.gym.backend.gym.Gym;
import com.gym.backend.user.Coach;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "gym_classes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GymClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", updatable = false)
    private Gym gym;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coach_id")
    @Setter
    private Coach coach;

    @Column(nullable = false, length = 150)
    @Setter
    private String title;

    @Column(name = "start_time", nullable = false)
    @Setter
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    @Setter
    private LocalDateTime endTime;

    @Column(nullable = false)
    @Setter
    private int capacity;

    @Column(name = "cancelled_at")
    @Setter
    private Instant cancelledAt;

    public GymClass(Gym gym, Coach coach, String title, LocalDateTime startTime, LocalDateTime endTime, int capacity) {
        this.gym = gym;
        this.coach = coach;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
    }

    /** Derived, never stored. {@code now} is the gym's local (Cairo) time. */
    public ClassStatus status(LocalDateTime now) {
        if (cancelledAt != null) {
            return ClassStatus.CANCELLED;
        }
        if (now.isBefore(startTime)) {
            return ClassStatus.SCHEDULED;
        }
        return now.isBefore(endTime) ? ClassStatus.IN_PROGRESS : ClassStatus.COMPLETED;
    }
}
