package com.example.autoserviceapi;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.ItemServicoOs;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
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
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente média de serviço");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento("52998224725");
        cliente = clienteRepository.save(cliente);

        Servico servico = new Servico();
        servico.setNome("Alinhamento - teste média");
        servico.setPrecoAtual(new BigDecimal("80.00"));
        servico = servicoRepository.save(servico);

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
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente validação duração");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento("52998224725");
        cliente = clienteRepository.save(cliente);
        Servico servico = new Servico();
        servico.setNome("Troca filtro - teste duração");
        servico.setPrecoAtual(new BigDecimal("45.00"));
        servico = servicoRepository.save(servico);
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

    private Long criarItemEmExecucao(Cliente cliente, Servico servico, String placa) {
        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca("Teste");
        veiculo.setModelo("Modelo");
        veiculo.setAno(2024);
        veiculo = veiculoRepository.save(veiculo);

        OrdemServico ordem = ordemServicoRepository.save(new OrdemServico(veiculo));
        ordem.iniciarDiagnostico();
        ordem.concluirDiagnostico();
        ordem.aprovarOrcamento();
        return itemServicoOsRepository.save(new ItemServicoOs(ordem, servico)).getId();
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
