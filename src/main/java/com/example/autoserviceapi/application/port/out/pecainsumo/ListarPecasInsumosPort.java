package com.example.autoserviceapi.application.port.out.pecainsumo;

import com.example.autoserviceapi.domain.PecaInsumo;

import java.util.List;

public interface ListarPecasInsumosPort {

    List<PecaInsumo> listarPorIdCrescente();
}
