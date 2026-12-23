package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.veiculo.ListarVeiculosUseCase;
import com.example.autoserviceapi.application.port.in.veiculo.VeiculoResumo;
import com.example.autoserviceapi.application.port.out.veiculo.ListarVeiculosPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListarVeiculosUseCaseImpl implements ListarVeiculosUseCase {

    private final ListarVeiculosPort listarVeiculosPort;

    public ListarVeiculosUseCaseImpl(ListarVeiculosPort listarVeiculosPort) {
        this.listarVeiculosPort = listarVeiculosPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VeiculoResumo> listarVeiculos() {
        return listarVeiculosPort.listarPorIdCrescente().stream()
                .map(veiculo -> new VeiculoResumo(
                        veiculo.getId(),
                        veiculo.getCliente().getId(),
                        veiculo.getPlaca(),
                        veiculo.getMarca(),
                        veiculo.getModelo(),
                        veiculo.getAno()
                ))
                .toList();
    }
}
