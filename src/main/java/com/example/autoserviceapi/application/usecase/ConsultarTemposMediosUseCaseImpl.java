package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.servico.ConsultarTemposMediosUseCase;
import com.example.autoserviceapi.application.port.in.servico.TempoMedioServico;
import com.example.autoserviceapi.application.port.out.servico.ConsultarTemposMediosPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultarTemposMediosUseCaseImpl implements ConsultarTemposMediosUseCase {

    private final ConsultarTemposMediosPort consultarTemposMediosPort;

    public ConsultarTemposMediosUseCaseImpl(ConsultarTemposMediosPort consultarTemposMediosPort) {
        this.consultarTemposMediosPort = consultarTemposMediosPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TempoMedioServico> consultarTemposMedios() {
        return consultarTemposMediosPort.consultarTemposMedios();
    }
}
