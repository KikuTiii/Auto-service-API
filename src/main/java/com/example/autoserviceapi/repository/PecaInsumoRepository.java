package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.PecaInsumo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface PecaInsumoRepository extends JpaRepository<PecaInsumo, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PecaInsumo> findOneById(Long id);

    List<PecaInsumo> findAllByOrderByIdAsc();
}
