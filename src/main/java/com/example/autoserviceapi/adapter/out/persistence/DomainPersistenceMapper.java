package com.example.autoserviceapi.adapter.out.persistence;

import com.example.autoserviceapi.adapter.out.persistence.entity.*;
import com.example.autoserviceapi.domain.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DomainPersistenceMapper {

    public Cliente toDomain(ClienteJpaEntity entity) {
        if (entity == null) return null;
        return Cliente.reconstituir(
                entity.getId(),
                entity.getNome(),
                entity.getTipoDocumento(),
                entity.getDocumento(),
                entity.isAtivo());
    }

    public ClienteJpaEntity toEntity(Cliente cliente) {
        if (cliente == null) return null;
        ClienteJpaEntity entity = new ClienteJpaEntity();
        entity.setId(cliente.getId());
        entity.setNome(cliente.getNome());
        entity.setTipoDocumento(cliente.getTipoDocumento());
        entity.setDocumento(cliente.getDocumento());
        entity.setAtivo(cliente.isAtivo());
        return entity;
    }

    public Veiculo toDomain(VeiculoJpaEntity entity) {
        if (entity == null) return null;
        Veiculo veiculo = new Veiculo();
        veiculo.setId(entity.getId());
        veiculo.setCliente(toDomain(entity.getCliente()));
        veiculo.setPlaca(entity.getPlaca());
        veiculo.setMarca(entity.getMarca());
        veiculo.setModelo(entity.getModelo());
        veiculo.setAno(entity.getAno());
        return veiculo;
    }

    public VeiculoJpaEntity toEntity(Veiculo veiculo, ClienteJpaEntity cliente) {
        if (veiculo == null) return null;
        VeiculoJpaEntity entity = new VeiculoJpaEntity();
        entity.setId(veiculo.getId());
        entity.setCliente(cliente);
        entity.setPlaca(veiculo.getPlaca());
        entity.setMarca(veiculo.getMarca());
        entity.setModelo(veiculo.getModelo());
        entity.setAno(veiculo.getAno());
        return entity;
    }

    public Servico toDomain(ServicoJpaEntity entity) {
        if (entity == null) return null;
        Servico servico = new Servico();
        servico.setId(entity.getId());
        servico.setNome(entity.getNome());
        servico.setPrecoAtual(entity.getPrecoAtual());
        return servico;
    }

    public ServicoJpaEntity toEntity(Servico servico) {
        if (servico == null) return null;
        ServicoJpaEntity entity = new ServicoJpaEntity();
        entity.setId(servico.getId());
        entity.setNome(servico.getNome());
        entity.setPrecoAtual(servico.getPrecoAtual());
        return entity;
    }

    public PecaInsumo toDomain(PecaInsumoJpaEntity entity) {
        if (entity == null) return null;
        PecaInsumo peca = new PecaInsumo();
        peca.setId(entity.getId());
        peca.setNome(entity.getNome());
        peca.setTipo(entity.getTipo());
        peca.setPrecoAtual(entity.getPrecoAtual());
        peca.setQuantidadeEstoque(entity.getQuantidadeEstoque());
        return peca;
    }

    public PecaInsumoJpaEntity toEntity(PecaInsumo peca) {
        if (peca == null) return null;
        PecaInsumoJpaEntity entity = new PecaInsumoJpaEntity();
        entity.setId(peca.getId());
        entity.setNome(peca.getNome());
        entity.setTipo(peca.getTipo());
        entity.setPrecoAtual(peca.getPrecoAtual());
        entity.setQuantidadeEstoque(peca.getQuantidadeEstoque());
        return entity;
    }

    public OrdemServico toDomain(OrdemServicoJpaEntity entity) {
        OrdemServico ordem = toDomainResumo(entity);
        if (ordem != null) {
            List<ItemPecaOs> itens = entity.getItensPeca().stream()
                    .map(item -> toDomain(item, ordem))
                    .toList();
            ordem.restaurarItensPeca(itens);
        }
        return ordem;
    }

    public OrdemServico toDomainResumo(OrdemServicoJpaEntity entity) {
        if (entity == null) return null;
        return OrdemServico.reconstituir(
                entity.getId(),
                toDomain(entity.getCliente()),
                toDomain(entity.getVeiculo()),
                entity.getStatus(),
                entity.getDataSolicitacao(),
                entity.getInicioExecucao(),
                entity.getFimExecucao(),
                entity.getDataEntrega());
    }

    public OrdemServicoJpaEntity toEntity(
            OrdemServico ordem,
            ClienteJpaEntity cliente,
            VeiculoJpaEntity veiculo
    ) {
        if (ordem == null) return null;
        OrdemServicoJpaEntity entity = new OrdemServicoJpaEntity();
        entity.setId(ordem.getId());
        entity.setCliente(cliente);
        entity.setVeiculo(veiculo);
        entity.setStatus(ordem.getStatus());
        entity.setDataSolicitacao(ordem.getDataSolicitacao());
        entity.setInicioExecucao(ordem.getInicioExecucao());
        entity.setFimExecucao(ordem.getFimExecucao());
        entity.setDataEntrega(ordem.getDataEntrega());
        return entity;
    }

    public ItemServicoOs toDomain(ItemServicoOsJpaEntity entity) {
        if (entity == null) return null;
        return ItemServicoOs.reconstituir(
                entity.getId(),
                toDomainResumo(entity.getOrdemServico()),
                toDomain(entity.getServico()),
                entity.getPrecoUnitarioAplicado(),
                entity.getDuracaoExecucaoMinutos());
    }

    public ItemServicoOsJpaEntity toEntity(
            ItemServicoOs item,
            OrdemServicoJpaEntity ordemServico,
            ServicoJpaEntity servico
    ) {
        ItemServicoOsJpaEntity entity = new ItemServicoOsJpaEntity();
        entity.setId(item.getId());
        entity.setOrdemServico(ordemServico);
        entity.setServico(servico);
        entity.setPrecoUnitarioAplicado(item.getPrecoUnitarioAplicado());
        entity.setDuracaoExecucaoMinutos(item.getDuracaoExecucaoMinutos());
        return entity;
    }

    public ItemPecaOs toDomain(ItemPecaOsJpaEntity entity) {
        if (entity == null) return null;
        return toDomain(entity, toDomainResumo(entity.getOrdemServico()));
    }

    private ItemPecaOs toDomain(ItemPecaOsJpaEntity entity, OrdemServico ordem) {
        return ItemPecaOs.reconstituir(
                entity.getId(),
                ordem,
                toDomain(entity.getPecaInsumo()),
                entity.getQuantidade(),
                entity.getPrecoUnitarioAplicado());
    }

    public ItemPecaOsJpaEntity toEntity(
            ItemPecaOs item,
            OrdemServicoJpaEntity ordemServico,
            PecaInsumoJpaEntity pecaInsumo
    ) {
        ItemPecaOsJpaEntity entity = new ItemPecaOsJpaEntity();
        entity.setId(item.getId());
        entity.setOrdemServico(ordemServico);
        entity.setPecaInsumo(pecaInsumo);
        entity.setQuantidade(item.getQuantidade());
        entity.setPrecoUnitarioAplicado(item.getPrecoUnitarioAplicado());
        return entity;
    }

    public Usuario toDomain(UsuarioJpaEntity entity) {
        if (entity == null) return null;
        return Usuario.reconstituir(
                entity.getId(),
                entity.getUsername(),
                entity.getSenhaHash(),
                entity.getPapel(),
                toDomain(entity.getCliente()),
                entity.isAtivo());
    }

    public UsuarioJpaEntity toEntity(Usuario usuario, ClienteJpaEntity cliente) {
        UsuarioJpaEntity entity = new UsuarioJpaEntity();
        entity.setId(usuario.getId());
        entity.setUsername(usuario.getUsername());
        entity.setSenhaHash(usuario.getSenhaHash());
        entity.setPapel(usuario.getPapel());
        entity.setCliente(cliente);
        entity.setAtivo(usuario.isAtivo());
        return entity;
    }
}
