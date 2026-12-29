package com.gym.backend.common;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

/**
 * Base for data owned by one gym. It deliberately has no findById or findAll,
 * so every read has to name the gym.
 */
@NoRepositoryBean
public interface GymScopedRepository<T> extends Repository<T, Long> {

    <S extends T> S save(S entity);

    void delete(T entity);

    Optional<T> findByIdAndGymId(Long id, Long gymId);

    List<T> findAllByGymId(Long gymId);
}
