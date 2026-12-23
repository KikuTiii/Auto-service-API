package com.example.autoserviceapi;

import com.example.autoserviceapi.adapter.out.persistence.entity.ClienteJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.OrdemServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.ServicoJpaEntity;
import com.example.autoserviceapi.adapter.out.persistence.entity.VeiculoJpaEntity;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.security.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class OrdemServicoHexagonalIntegrationTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void abreBuscaEListaOrdensPeloFluxoDaAplicacao() throws Exception {
        ClienteJpaEntity cliente = clienteRepository.save(
                PersistenceTestFixtures.cliente("Cliente fluxo hexagonal", "52998224725"));

        VeiculoJpaEntity veiculo = veiculoRepository.save(PersistenceTestFixtures.veiculo(cliente, "HEX1A01"));
        Long veiculoId = veiculo.getId();

        ServicoJpaEntity servico = servicoRepository.save(
                PersistenceTestFixtures.servico("Revisão hexagonal", "125.00"));

        mockMvc.perform(post("/ordens-servico")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipoDocumento":"CPF","documento":"%s","veiculoId":%d,"servicoIds":[%d]}
                                """.formatted(cliente.getDocumento(), veiculo.getId(), servico.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(StatusOrdemServico.RECEBIDA.name()))
                .andExpect(jsonPath("$.servicos.length()").value(1))
                .andExpect(jsonPath("$.valorTotal").value(125.00));
        Long ordemId = ordemServicoRepository.findAllByOrderByIdAsc().stream()
                .filter(ordem -> ordem.getVeiculo().getId().equals(veiculoId))
                .map(OrdemServicoJpaEntity::getId)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/ordens-servico/{id}", ordemId).with(jwtCliente(cliente.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ordemServicoId").value(ordemId))
                .andExpect(jsonPath("$.servicos[0].servicoId").value(servico.getId()));

        mockMvc.perform(get("/ordens-servico").with(jwtCliente(cliente.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ordemServicoId").value(ordemId));
    }

    private RequestPostProcessor jwtCliente(Long clienteId) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(jwt -> jwt.subject("cliente-" + clienteId).claim("clienteId", clienteId))
                .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"));
    }
}
