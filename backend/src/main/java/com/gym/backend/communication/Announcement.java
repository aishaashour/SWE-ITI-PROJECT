package com.gym.backend.communication;

import com.gym.backend.gym.Gym;
import com.gym.backend.user.Administrator;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "announcements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", updatable = false)
    private Gym gym;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "published_by", updatable = false)
    private Administrator publishedBy;

    @Column(nullable = false, length = 200)
    @Setter
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    @Setter
    private String content;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    public Announcement(Gym gym, Administrator publishedBy, String title, String content) {
        this.gym = gym;
        this.publishedBy = publishedBy;
        this.title = title;
        this.content = content;
        this.publishedAt = Instant.now();
    }
}
