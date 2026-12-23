package com.example.autoserviceapi;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import com.example.autoserviceapi.repository.PecaInsumoRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.security.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class OrdemServicoPecasIntegrationTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @Autowired
    private PecaInsumoRepository pecaInsumoRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private ItemServicoOsRepository itemServicoOsRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void endpointAdicionaPecaSomenteDuranteDiagnosticoSemBaixarEstoque() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente teste OS");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento(String.format("%011d", Math.abs(System.nanoTime() % 100_000_000_000L)));
        cliente = clienteRepository.save(cliente);

        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca("TST1A01");
        veiculo.setMarca("Teste");
        veiculo.setModelo("Modelo");
        veiculo.setAno(2024);
        veiculo = veiculoRepository.save(veiculo);

        OrdemServico ordemEmDiagnostico = ordemServicoRepository.save(new OrdemServico(veiculo));
        ordemEmDiagnostico.iniciarDiagnostico();
        OrdemServico ordemRecebida = ordemServicoRepository.save(new OrdemServico(veiculo));

        PecaInsumo peca = new PecaInsumo();
        peca.setNome("Filtro teste");
        peca.setTipo(TipoPecaInsumo.PECA);
        peca.setPrecoAtual(new BigDecimal("25.50"));
        peca.setQuantidadeEstoque(8);
        peca = pecaInsumoRepository.save(peca);
        Long pecaId = peca.getId();

        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemEmDiagnostico.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":" + pecaId + ",\"quantidade\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.EM_DIAGNOSTICO.name()))
                .andExpect(jsonPath("$.pecasInsumos.length()").value(1))
                .andExpect(jsonPath("$.pecasInsumos[0].quantidade").value(2))
                .andExpect(jsonPath("$.pecasInsumos[0].precoUnitarioAplicado").value(25.50))
                .andExpect(jsonPath("$.pecasInsumos[0].subtotal").value(51.00))
                .andExpect(jsonPath("$.valorTotal").value(51.00));

        mockMvc.perform(get("/ordens-servico/{id}", ordemEmDiagnostico.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pecasInsumos.length()").value(1))
                .andExpect(jsonPath("$.valorTotal").value(51.00));

        assertEquals(8, pecaInsumoRepository.findById(peca.getId()).orElseThrow().getQuantidadeEstoque());

        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemRecebida.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":" + pecaId + ",\"quantidade\":1}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemEmDiagnostico.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":" + pecaId + ",\"quantidade\":1}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemEmDiagnostico.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":" + pecaId + ",\"quantidade\":0}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemEmDiagnostico.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":9223372036854775807,\"quantidade\":1}"))
                .andExpect(status().isNotFound());

        peca.setQuantidadeEstoque(0);
        pecaInsumoRepository.saveAndFlush(peca);
        mockMvc.perform(delete("/pecas-insumos/{id}", pecaId))
                .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void aprovacaoBaixaEstoqueUmaVezERejeicaoNaoBaixa() throws Exception {
        Cliente cliente = criarCliente();
        Cliente outroCliente = criarCliente("11144477735");
        Veiculo veiculo = criarVeiculo(cliente, "TST1A02");
        PecaInsumo peca = criarPeca("Filtro aprovação", 8);

        OrdemServico ordemAprovada = ordemServicoRepository.save(new OrdemServico(veiculo));
        iniciarDiagnosticoEAdicionarPeca(ordemAprovada.getId(), peca.getId(), 3);
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico/concluir", ordemAprovada.getId()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.AGUARDANDO_APROVACAO.name()));

        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordemAprovada.getId())
                        .with(csrf()).with(jwtCliente(outroCliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(outroCliente)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordemAprovada.getId())
                        .with(csrf()).with(jwtCliente(cliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.EM_EXECUCAO.name()));
        assertEquals(5, pecaInsumoRepository.findById(peca.getId()).orElseThrow().getQuantidadeEstoque());

        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordemAprovada.getId())
                        .with(csrf()).with(jwtCliente(cliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(cliente)))
                .andExpect(status().isConflict());
        assertEquals(5, pecaInsumoRepository.findById(peca.getId()).orElseThrow().getQuantidadeEstoque());

        OrdemServico ordemRejeitada = ordemServicoRepository.save(new OrdemServico(veiculo));
        iniciarDiagnosticoEAdicionarPeca(ordemRejeitada.getId(), peca.getId(), 2);
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico/concluir", ordemRejeitada.getId()).with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/ordens-servico/{id}/orcamento/rejeitar", ordemRejeitada.getId())
                        .with(csrf()).with(jwtCliente(outroCliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(outroCliente)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/ordens-servico/{id}/orcamento/rejeitar", ordemRejeitada.getId())
                        .with(csrf()).with(jwtCliente(cliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.REJEITADA.name()));
        assertEquals(5, pecaInsumoRepository.findById(peca.getId()).orElseThrow().getQuantidadeEstoque());

        OrdemServico ordemComDocumentoDesconhecido = ordemServicoRepository.save(new OrdemServico(veiculo));
        iniciarDiagnosticoEAdicionarPeca(ordemComDocumentoDesconhecido.getId(), peca.getId(), 1);
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico/concluir", ordemComDocumentoDesconhecido.getId())
                        .with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordemComDocumentoDesconhecido.getId())
                        .with(csrf()).with(jwtCliente(outroCliente.getId())).contentType(MediaType.APPLICATION_JSON)
                        .content(decisao(cliente, "12345678909")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void aprovacaoComEstoqueInsuficienteRetornaConflitoESemAlterarStatus() throws Exception {
        Cliente cliente = criarCliente();
        Veiculo veiculo = criarVeiculo(cliente, "TST1A03");
        PecaInsumo peca = criarPeca("Filtro sem saldo", 1);
        OrdemServico ordem = ordemServicoRepository.save(new OrdemServico(veiculo));

        iniciarDiagnosticoEAdicionarPeca(ordem.getId(), peca.getId(), 2);
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico/concluir", ordem.getId()).with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordem.getId())
                        .with(csrf()).with(jwtCliente(cliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(cliente)))
                .andExpect(status().isConflict());

        assertEquals(StatusOrdemServico.AGUARDANDO_APROVACAO,
                ordemServicoRepository.findById(ordem.getId()).orElseThrow().getStatus());
        assertEquals(1, pecaInsumoRepository.findById(peca.getId()).orElseThrow().getQuantidadeEstoque());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void finalizaExecucaoEEntregaSomenteNaOrdemPermitida() throws Exception {
        Cliente cliente = criarCliente();
        Veiculo veiculo = criarVeiculo(cliente, "TST1A04");
        OrdemServico ordem = ordemServicoRepository.save(new OrdemServico(veiculo));
        Servico servico = new Servico();
        servico.setNome("Serviço teste ciclo");
        servico.setPrecoAtual(new BigDecimal("75.00"));
        servico = servicoRepository.save(servico);
        ItemServicoOs itemServico = itemServicoOsRepository.save(new ItemServicoOs(ordem, servico));

        mockMvc.perform(finalizar(ordem.getId(), itemServico.getId()))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/ordens-servico/{id}/entregar", ordem.getId()).with(csrf()))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/ordens-servico/{id}/diagnostico", ordem.getId()).with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico/concluir", ordem.getId()).with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/ordens-servico/{id}/orcamento/aprovar", ordem.getId())
                        .with(csrf()).with(jwtCliente(cliente.getId()))
                        .contentType(MediaType.APPLICATION_JSON).content(decisao(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicioExecucao").isNotEmpty());

        mockMvc.perform(post("/ordens-servico/{id}/entregar", ordem.getId()).with(csrf()))
                .andExpect(status().isConflict());

        mockMvc.perform(finalizar(ordem.getId(), itemServico.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.FINALIZADA.name()))
                .andExpect(jsonPath("$.fimExecucao").isNotEmpty())
                .andExpect(jsonPath("$.servicos[0].duracaoExecucaoMinutos").value(30));
        mockMvc.perform(finalizar(ordem.getId(), itemServico.getId()))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/ordens-servico/{id}/entregar", ordem.getId()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.ENTREGUE.name()))
                .andExpect(jsonPath("$.dataEntrega").isNotEmpty());
        mockMvc.perform(post("/ordens-servico/{id}/entregar", ordem.getId()).with(csrf()))
                .andExpect(status().isConflict());
    }

    private void iniciarDiagnosticoEAdicionarPeca(Long ordemId, Long pecaId, int quantidade) throws Exception {
        mockMvc.perform(post("/ordens-servico/{id}/diagnostico", ordemId).with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/ordens-servico/{id}/pecas-insumos", ordemId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pecaInsumoId\":" + pecaId + ",\"quantidade\":" + quantidade + "}"))
                .andExpect(status().isOk());
    }

    private Cliente criarCliente() {
        return criarCliente("52998224725");
    }

    private Cliente criarCliente(String documento) {
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente teste decisão");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento(documento);
        return clienteRepository.save(cliente);
    }

    private String decisao(Cliente cliente) {
        return decisao(cliente, cliente.getDocumento());
    }

    private String decisao(Cliente cliente, String documento) {
        return "{\"tipoDocumento\":\"" + cliente.getTipoDocumento().name()
                + "\",\"documento\":\"" + documento + "\"}";
    }

    private RequestPostProcessor jwtCliente(Long clienteId) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(jwt -> jwt.subject("cliente-" + clienteId).claim("clienteId", clienteId)
                        .claim("roles", java.util.List.of("CLIENTE")))
                .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder finalizar(
            Long ordemId, Long itemServicoId
    ) {
        return post("/ordens-servico/{id}/finalizar", ordemId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"servicos\":[{\"itemServicoId\":" + itemServicoId
                        + ",\"duracaoMinutos\":30}]}");
    }

    private Veiculo criarVeiculo(Cliente cliente, String placa) {
        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca("Teste");
        veiculo.setModelo("Modelo");
        veiculo.setAno(2024);
        return veiculoRepository.save(veiculo);
    }

    private PecaInsumo criarPeca(String nome, int estoque) {
        PecaInsumo peca = new PecaInsumo();
        peca.setNome(nome);
        peca.setTipo(TipoPecaInsumo.PECA);
        peca.setPrecoAtual(new BigDecimal("25.50"));
        peca.setQuantidadeEstoque(estoque);
        return pecaInsumoRepository.save(peca);
    }
}
