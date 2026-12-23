package com.example.autoserviceapi.application.port.in.auth;

public interface LoginUseCase {

    LoginResultado autenticar(LoginCommand command);
}
