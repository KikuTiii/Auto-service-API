package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.auth.CriarContaClienteCommand;
import com.example.autoserviceapi.application.port.in.auth.CriarContaClienteUseCase;
import com.example.autoserviceapi.application.port.out.auth.SalvarUsuarioPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarDisponibilidadeContaPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarSenhaPort;
import com.example.autoserviceapi.application.port.out.cliente.BuscarClienteAtivoPorIdPort;
import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import com.example.autoserviceapi.exception.ClienteAtivoNaoEncontradoException;
import com.example.autoserviceapi.exception.ContaClienteJaExisteException;
import com.example.autoserviceapi.exception.UsernameJaEmUsoException;

public class CriarContaClienteUseCaseImpl implements CriarContaClienteUseCase {

    private final BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort;
    private final VerificarDisponibilidadeContaPort verificarDisponibilidadeContaPort;
    private final VerificarSenhaPort verificarSenhaPort;
    private final SalvarUsuarioPort salvarUsuarioPort;

    public CriarContaClienteUseCaseImpl(
            BuscarClienteAtivoPorIdPort buscarClienteAtivoPorIdPort,
            VerificarDisponibilidadeContaPort verificarDisponibilidadeContaPort,
            VerificarSenhaPort verificarSenhaPort,
            SalvarUsuarioPort salvarUsuarioPort
    ) {
        this.buscarClienteAtivoPorIdPort = buscarClienteAtivoPorIdPort;
        this.verificarDisponibilidadeContaPort = verificarDisponibilidadeContaPort;
        this.verificarSenhaPort = verificarSenhaPort;
        this.salvarUsuarioPort = salvarUsuarioPort;
    }

    @Override
    public void criarConta(CriarContaClienteCommand command) {
        var cliente = buscarClienteAtivoPorIdPort.buscarAtivoPorId(command.clienteId())
                .orElseThrow(ClienteAtivoNaoEncontradoException::new);
        String username = command.username().strip();
        if (verificarDisponibilidadeContaPort.usernameEmUso(username)) {
            throw new UsernameJaEmUsoException();
        }
        if (verificarDisponibilidadeContaPort.clienteJaPossuiConta(command.clienteId())) {
            throw new ContaClienteJaExisteException();
        }
        salvarUsuarioPort.salvar(new Usuario(
                username,
                verificarSenhaPort.codificar(command.password()),
                PapelUsuario.CLIENTE,
                cliente));
    }
}
