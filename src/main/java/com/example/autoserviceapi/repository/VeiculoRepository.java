package com.example.autoserviceapi.repository;

import com.example.autoserviceapi.domain.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    boolean existsByPlaca(String placa);

    List<Veiculo> findAllByOrderByIdAsc();

    List<Veiculo> id(Long id);
}
