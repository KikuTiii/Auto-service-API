package com.example.autoserviceapi.domain;

import com.example.autoserviceapi.domain.enums.TipoDocumento;

public class Cliente {

    private Long id;

    private String nome;

    private TipoDocumento tipoDocumento;

    private String documento;

    private boolean ativo = true;

    public Cliente() {
    }

    public static Cliente reconstituir(
            Long id,
            String nome,
            TipoDocumento tipoDocumento,
            String documento,
            boolean ativo
    ) {
        Cliente cliente = new Cliente();
        cliente.id = id;
        cliente.nome = nome;
        cliente.tipoDocumento = tipoDocumento;
        cliente.documento = documento;
        cliente.ativo = ativo;
        return cliente;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }
}
