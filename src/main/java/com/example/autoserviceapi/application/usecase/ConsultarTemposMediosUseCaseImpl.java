package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.ConsultarTemposMediosUseCase;
import com.example.autoserviceapi.application.port.in.servico.TempoMedioServico;
import com.example.autoserviceapi.application.port.out.servico.ConsultarTemposMediosPort;

import java.util.List;

public class ConsultarTemposMediosUseCaseImpl implements ConsultarTemposMediosUseCase {

    private final ConsultarTemposMediosPort consultarTemposMediosPort;

    public ConsultarTemposMediosUseCaseImpl(ConsultarTemposMediosPort consultarTemposMediosPort) {
        this.consultarTemposMediosPort = consultarTemposMediosPort;
    }

    @Override
    public List<TempoMedioServico> consultarTemposMedios() {
        return consultarTemposMediosPort.consultarTemposMedios();
    }
}
