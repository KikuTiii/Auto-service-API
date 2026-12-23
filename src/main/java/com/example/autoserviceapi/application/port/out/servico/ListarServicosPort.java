package com.example.autoserviceapi.application.port.out.servico;

import com.example.autoserviceapi.domain.Servico;

import java.util.List;

public interface ListarServicosPort {

    List<Servico> listarPorIdCrescente();
}
