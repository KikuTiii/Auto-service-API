package com.example.autoserviceapi.application.port.out.servico;

import com.example.autoserviceapi.application.port.in.servico.TempoMedioServico;

import java.util.List;

public interface ConsultarTemposMediosPort {

    List<TempoMedioServico> consultarTemposMedios();
}
