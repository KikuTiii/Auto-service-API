package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import com.example.autoserviceapi.dto.auth.CriarContaClienteRequest;
import com.example.autoserviceapi.dto.auth.LoginRequest;
import com.example.autoserviceapi.dto.auth.TokenResponse;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;

    public AutenticacaoService(UsuarioRepository usuarios, ClienteRepository clientes,
            PasswordEncoder passwordEncoder, TokenService tokens) {
        this.usuarios = usuarios; this.clientes = clientes;
        this.passwordEncoder = passwordEncoder; this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        Usuario usuario = usuarios.findByUsernameIgnoreCase(request.username().strip())
                .filter(Usuario::isAtivo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
        TokenService.TokenResult token = tokens.emitir(usuario);
        return new TokenResponse(token.value(), "Bearer", token.expiresAt());
    }

    @Transactional
    public void criarContaCliente(Long clienteId, CriarContaClienteRequest request) {
        Cliente cliente = clientes.findByIdAndAtivoTrue(clienteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente ativo não encontrado."));
        String username = request.username().strip();
        if (usuarios.existsByUsernameIgnoreCase(username))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nome de usuário já está em uso.");
        if (usuarios.existsByCliente_Id(clienteId))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este cliente já possui conta de acesso.");
        usuarios.save(new Usuario(username, passwordEncoder.encode(request.password()), PapelUsuario.CLIENTE, cliente));
    }

    public static class CredenciaisInvalidasException extends RuntimeException {
        public CredenciaisInvalidasException() { super("Usuário ou senha inválidos."); }
    }
}
