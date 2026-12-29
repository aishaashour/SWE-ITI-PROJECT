package com.gym.backend.membership;

import com.gym.backend.gym.Gym;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subscription_plans")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", updatable = false)
    private Gym gym;

    @Column(nullable = false, length = 100)
    @Setter
    private String name;

    @Column(name = "duration_days", nullable = false)
    @Setter
    private int durationDays;

    @Column(nullable = false, precision = 10, scale = 2)
    @Setter
    private BigDecimal price;

    @Column(nullable = false)
    @Setter
    private boolean active;

    public SubscriptionPlan(Gym gym, String name, int durationDays, BigDecimal price) {
        this.gym = gym;
        this.name = name;
        this.durationDays = durationDays;
        this.price = price;
        this.active = true;
    }
}
