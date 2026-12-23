package com.example.autoserviceapi;

import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ItemServicoOsJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.VeiculoJpaEntity;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest(properties = "app.security.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class TempoMedioServicoIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private VeiculoRepository veiculoRepository;
    @Autowired private ServicoRepository servicoRepository;
    @Autowired private OrdemServicoRepository ordemServicoRepository;
    @Autowired private ItemServicoOsRepository itemServicoOsRepository;

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void calculaMediaPorServicoUsandoDuracoesRegistradasAoFinalizarCadaOs() throws Exception {
        ClienteJpaEntity cliente = clienteRepository.save(
                PersistenceTestFixtures.cliente("Cliente média de serviço", "52998224725"));

        ServicoJpaEntity servico = servicoRepository.save(
                PersistenceTestFixtures.servico("Alinhamento - teste média", "80.00"));

        Long primeiroItemId = criarItemEmExecucao(cliente, servico, "TST2A01");
        Long segundoItemId = criarItemEmExecucao(cliente, servico, "TST2A02");

        mockMvc.perform(finalizar(primeiroItemId, 40))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicos[0].duracaoExecucaoMinutos").value(40));
        mockMvc.perform(finalizar(segundoItemId, 60))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicos[0].duracaoExecucaoMinutos").value(60));

        mockMvc.perform(get("/servicos/tempos-medios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].servicoId").value(servico.getId()))
                .andExpect(jsonPath("$[0].nomeServico").value("Alinhamento - teste média"))
                .andExpect(jsonPath("$[0].tempoMedioMinutos").value(50.0))
                .andExpect(jsonPath("$[0].quantidadeExecucoes").value(2));
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void finalizarExigeUmaDuracaoPositivaParaCadaItemDaOs() throws Exception {
        ClienteJpaEntity cliente = clienteRepository.save(
                PersistenceTestFixtures.cliente("Cliente validação duração", "52998224725"));
        ServicoJpaEntity servico = servicoRepository.save(
                PersistenceTestFixtures.servico("Troca filtro - teste duração", "45.00"));
        Long itemId = criarItemEmExecucao(cliente, servico, "TST2A03");

        mockMvc.perform(post("/ordens-servico/{id}/finalizar", itemServicoOsRepository.findById(itemId)
                        .orElseThrow().getOrdemServico().getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"servicos\":[]}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/ordens-servico/{id}/finalizar", itemServicoOsRepository.findById(itemId)
                        .orElseThrow().getOrdemServico().getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"servicos\":[{\"itemServicoId\":" + itemId
                                + ",\"duracaoMinutos\":0}]}"))
                .andExpect(status().isBadRequest());
    }

    private Long criarItemEmExecucao(ClienteJpaEntity cliente, ServicoJpaEntity servico, String placa) {
        VeiculoJpaEntity veiculo = veiculoRepository.save(PersistenceTestFixtures.veiculo(cliente, placa));
        OrdemServicoJpaEntity ordem = ordemServicoRepository.save(
                PersistenceTestFixtures.ordem(veiculo, StatusOrdemServico.EM_EXECUCAO));
        return itemServicoOsRepository.save(PersistenceTestFixtures.itemServico(ordem, servico)).getId();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder finalizar(
            Long itemServicoId, int duracaoMinutos
    ) throws Exception {
        Long ordemId = itemServicoOsRepository.findById(itemServicoId).orElseThrow()
                .getOrdemServico().getId();
        return post("/ordens-servico/{id}/finalizar", ordemId)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"servicos\":[{\"itemServicoId\":" + itemServicoId
                        + ",\"duracaoMinutos\":" + duracaoMinutos + "}]}");
    }
}
