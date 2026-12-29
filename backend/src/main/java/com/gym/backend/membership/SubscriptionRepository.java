package com.gym.backend.membership;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/** A subscription's gym is its membership's gym, so gym-scoped reads go through it. */
public interface SubscriptionRepository extends Repository<Subscription, Long> {

    <S extends Subscription> S save(S subscription);

    void delete(Subscription subscription);

    Optional<Subscription> findByIdAndMembershipGymId(Long id, Long gymId);

    List<Subscription> findAllByMembershipGymId(Long gymId);

    List<Subscription> findAllByMembershipIdAndMembershipGymId(Long membershipId, Long gymId);
}
