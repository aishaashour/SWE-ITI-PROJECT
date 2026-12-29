package com.gym.backend.classes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends Repository<Booking, Long> {

    <S extends Booking> S save(S booking);

    Optional<Booking> findByIdAndGymClassGymId(Long id, Long gymId);

    List<Booking> findAllByGymClassIdAndGymClassGymId(Long classId, Long gymId);

    Optional<Booking> findByGymClassIdAndClientId(Long classId, Long clientId);

    List<Booking> findAllByClientId(Long clientId);

    long countByGymClassIdAndStatus(Long classId, BookingStatus status);

    /** Across all gyms. */
    @Query("""
            select count(b) > 0 from Booking b
            where b.client.id = :clientId
              and b.status = com.gym.backend.classes.BookingStatus.BOOKED
              and b.gymClass.cancelledAt is null
              and b.gymClass.startTime < :end and b.gymClass.endTime > :start
            """)
    boolean hasOverlappingBooking(@Param("clientId") Long clientId,
                                  @Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);
}
