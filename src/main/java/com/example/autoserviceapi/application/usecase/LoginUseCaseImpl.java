package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.auth.LoginCommand;
import com.example.autoserviceapi.application.port.in.auth.LoginResultado;
import com.example.autoserviceapi.application.port.in.auth.LoginUseCase;
import com.example.autoserviceapi.application.port.out.auth.BuscarUsuarioPorUsernamePort;
import com.example.autoserviceapi.application.port.out.auth.EmitirTokenPort;
import com.example.autoserviceapi.application.port.out.auth.VerificarSenhaPort;
import com.example.autoserviceapi.exception.CredenciaisInvalidasException;

public class LoginUseCaseImpl implements LoginUseCase {

    private final BuscarUsuarioPorUsernamePort buscarUsuarioPorUsernamePort;
    private final VerificarSenhaPort verificarSenhaPort;
    private final EmitirTokenPort emitirTokenPort;

    public LoginUseCaseImpl(
            BuscarUsuarioPorUsernamePort buscarUsuarioPorUsernamePort,
            VerificarSenhaPort verificarSenhaPort,
            EmitirTokenPort emitirTokenPort
    ) {
        this.buscarUsuarioPorUsernamePort = buscarUsuarioPorUsernamePort;
        this.verificarSenhaPort = verificarSenhaPort;
        this.emitirTokenPort = emitirTokenPort;
    }

    @Override
    public LoginResultado autenticar(LoginCommand command) {
        var usuario = buscarUsuarioPorUsernamePort.buscarPorUsernameIgnoreCase(command.username().strip())
                .filter(usuarioEncontrado -> usuarioEncontrado.isAtivo()
                        && verificarSenhaPort.corresponde(command.password(), usuarioEncontrado.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
        EmitirTokenPort.TokenEmitido token = emitirTokenPort.emitir(usuario);
        return new LoginResultado(token.valor(), "Bearer", token.expiraEm());
    }
}
