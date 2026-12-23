package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.PapelUsuario;

public class Usuario {
    private Long id;

    private String username;

    private String senhaHash;

    private PapelUsuario papel;

    private Cliente cliente;

    private boolean ativo = true;

    protected Usuario() {
    }

    public Usuario(String username, String senhaHash, PapelUsuario papel, Cliente cliente) {
        this.username = username;
        this.senhaHash = senhaHash;
        this.papel = papel;
        this.cliente = cliente;
    }

    public static Usuario reconstituir(
            Long id,
            String username,
            String senhaHash,
            PapelUsuario papel,
            Cliente cliente,
            boolean ativo
    ) {
        Usuario usuario = new Usuario(username, senhaHash, papel, cliente);
        usuario.id = id;
        usuario.ativo = ativo;
        return usuario;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getSenhaHash() { return senhaHash; }
    public PapelUsuario getPapel() { return papel; }
    public Cliente getCliente() { return cliente; }
    public boolean isAtivo() { return ativo && (cliente == null || cliente.isAtivo()); }
}
