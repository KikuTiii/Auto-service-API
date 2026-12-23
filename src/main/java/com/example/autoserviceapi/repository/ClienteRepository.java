package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<ClienteJpaEntity, Long> {

    boolean existsByDocumento(String documento);

    Optional<ClienteJpaEntity> findByIdAndAtivoTrue(Long id);

    List<ClienteJpaEntity> findAllByAtivoTrueOrderByIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ClienteJpaEntity> findOneById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ClienteJpaEntity> findByTipoDocumentoAndDocumentoAndAtivoTrue(TipoDocumento tipo, String documento);
}
