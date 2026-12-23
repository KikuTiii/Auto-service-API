package com.example.autoserviceapi.application.port.out.pecainsumo;

import com.example.autoserviceapi.domain.PecaInsumo;

import java.util.Optional;

public interface BuscarPecaInsumoPort {

    Optional<PecaInsumo> buscarPorId(Long pecaInsumoId);

    Optional<PecaInsumo> buscarParaAlteracao(Long pecaInsumoId);
}
