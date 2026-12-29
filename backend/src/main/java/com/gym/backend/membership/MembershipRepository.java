package com.gym.backend.membership;

import com.gym.backend.common.GymScopedRepository;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends GymScopedRepository<Membership> {

    List<Membership> findAllByClientId(Long clientId);

    Optional<Membership> findByClientIdAndGymIdAndStatusNot(Long clientId, Long gymId, MembershipStatus status);
}
