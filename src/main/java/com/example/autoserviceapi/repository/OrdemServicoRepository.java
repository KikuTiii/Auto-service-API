package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.OrdemServico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrdemServico> findOneById(Long id);

    List<OrdemServico> findAllByOrderByIdAsc();

    boolean existsByVeiculo_Id(Long veiculoId);
}
