package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.adapter.out.persistence.entity.VeiculoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<VeiculoJpaEntity, Long> {

    boolean existsByPlaca(String placa);

    List<VeiculoJpaEntity> findAllByOrderByIdAsc();

    List<VeiculoJpaEntity> id(Long id);
}
