package com.gym.backend.membership;

import com.gym.backend.common.GymScopedRepository;
import java.util.List;

public interface JoinRequestRepository extends GymScopedRepository<JoinRequest> {

    // Client-owned view, across gyms.
    List<JoinRequest> findAllByClientId(Long clientId);
}
