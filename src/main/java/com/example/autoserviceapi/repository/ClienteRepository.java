package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByDocumento(String documento);

    Optional<Cliente> findByIdAndAtivoTrue(Long id);

    List<Cliente> findAllByAtivoTrueOrderByIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cliente> findOneById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cliente> findByTipoDocumentoAndDocumentoAndAtivoTrue(TipoDocumento tipo, String documento);
}
