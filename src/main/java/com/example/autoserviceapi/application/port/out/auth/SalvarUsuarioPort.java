package com.example.autoserviceapi.application.port.out.auth;

import com.example.autoserviceapi.domain.Usuario;

public interface SalvarUsuarioPort {

    Usuario salvar(Usuario usuario);
}
