package com.gym.backend.communication;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface NotificationRepository extends Repository<Notification, Long> {

    <S extends Notification> S save(S notification);

    // Notifications belong to a client, not a gym.
    Optional<Notification> findByIdAndClientId(Long id, Long clientId);

    List<Notification> findAllByClientIdOrderByCreatedAtDesc(Long clientId);
}
