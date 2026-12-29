package com.gym.backend.classes;

import com.gym.backend.common.GymScopedRepository;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GymClassRepository extends GymScopedRepository<GymClass> {

    /** Locks the class row, so two bookings cannot both take the last place. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from GymClass c where c.id = :id and c.gym.id = :gymId")
    Optional<GymClass> lockByIdAndGymId(@Param("id") Long id, @Param("gymId") Long gymId);

    /** Upcoming classes whose coach no longer works at the gym. */
    @Query("""
            select c from GymClass c
            where c.gym.id = :gymId and c.cancelledAt is null and c.startTime > :now
              and not exists (select 1 from Gym g join g.coaches co where g = c.gym and co = c.coach)
            """)
    List<GymClass> findNeedingReassignment(@Param("gymId") Long gymId, @Param("now") LocalDateTime now);

    // A coach's own classes, across gyms.
    List<GymClass> findAllByCoachId(Long coachId);
}
