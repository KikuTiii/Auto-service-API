package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.PapelUsuario;
import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String username;

    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private PapelUsuario papel;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", unique = true)
    private Cliente cliente;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Usuario() {}

    public Usuario(String username, String senhaHash, PapelUsuario papel, Cliente cliente) {
        this.username = username;
        this.senhaHash = senhaHash;
        this.papel = papel;
        this.cliente = cliente;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getSenhaHash() { return senhaHash; }
    public PapelUsuario getPapel() { return papel; }
    public Cliente getCliente() { return cliente; }
    public boolean isAtivo() { return ativo && (cliente == null || cliente.isAtivo()); }
}
