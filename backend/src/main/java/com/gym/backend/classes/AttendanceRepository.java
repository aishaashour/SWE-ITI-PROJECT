package com.gym.backend.classes;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/** A attendance's gym is its membership's gym, so gym-scoped reads go through it. */
public interface AttendanceRepository extends Repository<Attendance, Long> {

    <S extends Attendance> S save(S attendance);

    void delete(Attendance attendance);

    Optional<Attendance> findByIdAndMembershipGymId(Long id, Long gymId);

    List<Attendance> findAllByMembershipGymId(Long gymId);

    // A client's own history, across gyms.
    List<Attendance> findAllByMembershipClientId(Long clientId);
}
