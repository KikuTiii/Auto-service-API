package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.ServicoJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ServicoRepository extends JpaRepository<ServicoJpaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ServicoJpaEntity> findOneById(Long id);

    List<ServicoJpaEntity> findAllByOrderByIdAsc();
}
