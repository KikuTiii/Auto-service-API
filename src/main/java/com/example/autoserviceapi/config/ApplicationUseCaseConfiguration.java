package com.example.autoserviceapi.config;

import com.example.autoserviceapi.application.usecase.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({
        AtualizarClienteUseCaseImpl.class,
        AtualizarPecaInsumoUseCaseImpl.class,
        AtualizarServicoUseCaseImpl.class,
        AtualizarVeiculoUseCaseImpl.class,
        BuscarClienteAtivoPorDocumentoUseCaseImpl.class,
        BuscarClienteAtivoPorIdUseCaseImpl.class,
        BuscarPecaInsumoPorIdUseCaseImpl.class,
        BuscarServicoPorIdUseCaseImpl.class,
        BuscarVeiculoPorIdUseCaseImpl.class,
        CadastrarClienteUseCaseImpl.class,
        CadastrarPecaInsumoUseCaseImpl.class,
        CadastrarServicoUseCaseImpl.class,
        CadastrarVeiculoUseCaseImpl.class,
        ConsultarTemposMediosUseCaseImpl.class,
        CriarContaClienteUseCaseImpl.class,
        DeletarPecaInsumoUseCaseImpl.class,
        DeletarServicoUseCaseImpl.class,
        DeletarVeiculoUseCaseImpl.class,
        DesativarClienteUseCaseImpl.class,
        ListarClientesUseCaseImpl.class,
        ListarPecasInsumosUseCaseImpl.class,
        ListarServicosUseCaseImpl.class,
        ListarVeiculosUseCaseImpl.class,
        LoginUseCaseImpl.class,
        OrdemServicoUseCaseImpl.class,
        RegistrarEntradaEstoqueUseCaseImpl.class,
        RegistrarSaidaEstoqueUseCaseImpl.class
})
public class ApplicationUseCaseConfiguration {
}
