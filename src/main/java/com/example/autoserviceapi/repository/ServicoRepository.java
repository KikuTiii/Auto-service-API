package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.Servico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Servico> findOneById(Long id);

    List<Servico> findAllByOrderByIdAsc();
}
