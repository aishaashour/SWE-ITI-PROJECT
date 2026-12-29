package com.gym.backend.gym;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GymRepository extends JpaRepository<Gym, Long> {

    List<Gym> findAllByStatus(GymStatus status);

    List<Gym> findAllByAdministratorsId(Long administratorId);

    List<Gym> findAllByCoachesId(Long coachId);

    boolean existsByIdAndAdministratorsId(Long gymId, Long administratorId);

    boolean existsByIdAndCoachesId(Long gymId, Long coachId);
}
