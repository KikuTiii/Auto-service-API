package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServicoJpaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrdemServicoJpaEntity> findOneById(Long id);

    List<OrdemServicoJpaEntity> findAllByOrderByIdAsc();

    boolean existsByVeiculo_Id(Long veiculoId);
}
