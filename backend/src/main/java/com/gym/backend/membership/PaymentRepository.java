package com.gym.backend.membership;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface PaymentRepository extends Repository<Payment, Long> {

    <S extends Payment> S save(S payment);

    Optional<Payment> findByIdAndSubscriptionMembershipGymId(Long id, Long gymId);

    List<Payment> findAllBySubscriptionMembershipGymId(Long gymId);
}
