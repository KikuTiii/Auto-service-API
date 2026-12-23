package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.PecaInsumoJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface PecaInsumoRepository extends JpaRepository<PecaInsumoJpaEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PecaInsumoJpaEntity> findOneById(Long id);

    List<PecaInsumoJpaEntity> findAllByOrderByIdAsc();
}
