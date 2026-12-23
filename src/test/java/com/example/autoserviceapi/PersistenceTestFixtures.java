package com.example.autoserviceapi;

import com.example.autoserviceapi.adapter.out.persistence.entity.*;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;

import java.math.BigDecimal;
import java.time.Instant;

final class PersistenceTestFixtures {

    private PersistenceTestFixtures() {
    }

    static ClienteJpaEntity cliente(String nome, String documento) {
        ClienteJpaEntity cliente = new ClienteJpaEntity();
        cliente.setNome(nome);
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento(documento);
        return cliente;
    }

    static VeiculoJpaEntity veiculo(ClienteJpaEntity cliente, String placa) {
        VeiculoJpaEntity veiculo = new VeiculoJpaEntity();
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca("Teste");
        veiculo.setModelo("Modelo");
        veiculo.setAno(2024);
        return veiculo;
    }

    static ServicoJpaEntity servico(String nome, String preco) {
        ServicoJpaEntity servico = new ServicoJpaEntity();
        servico.setNome(nome);
        servico.setPrecoAtual(new BigDecimal(preco));
        return servico;
    }

    static PecaInsumoJpaEntity peca(String nome, String preco, int estoque) {
        PecaInsumoJpaEntity peca = new PecaInsumoJpaEntity();
        peca.setNome(nome);
        peca.setTipo(TipoPecaInsumo.PECA);
        peca.setPrecoAtual(new BigDecimal(preco));
        peca.setQuantidadeEstoque(estoque);
        return peca;
    }

    static OrdemServicoJpaEntity ordem(VeiculoJpaEntity veiculo, StatusOrdemServico status) {
        OrdemServicoJpaEntity ordem = new OrdemServicoJpaEntity();
        ordem.setCliente(veiculo.getCliente());
        ordem.setVeiculo(veiculo);
        ordem.setStatus(status);
        ordem.setDataSolicitacao(Instant.now());
        if (status == StatusOrdemServico.EM_EXECUCAO) {
            ordem.setInicioExecucao(Instant.now());
        }
        return ordem;
    }

    static ItemServicoOsJpaEntity itemServico(OrdemServicoJpaEntity ordem, ServicoJpaEntity servico) {
        ItemServicoOsJpaEntity item = new ItemServicoOsJpaEntity();
        item.setOrdemServico(ordem);
        item.setServico(servico);
        item.setPrecoUnitarioAplicado(servico.getPrecoAtual());
        return item;
    }

    static UsuarioJpaEntity usuario(
            String username,
            String senhaHash,
            PapelUsuario papel,
            ClienteJpaEntity cliente
    ) {
        UsuarioJpaEntity usuario = new UsuarioJpaEntity();
        usuario.setUsername(username);
        usuario.setSenhaHash(senhaHash);
        usuario.setPapel(papel);
        usuario.setCliente(cliente);
        return usuario;
    }
}
