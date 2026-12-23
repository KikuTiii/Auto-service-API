package com.example.autoserviceapi;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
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
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente fluxo hexagonal");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento("52998224725");
        cliente = clienteRepository.save(cliente);

        Veiculo veiculo = new Veiculo();
        veiculo.setCliente(cliente);
        veiculo.setPlaca("HEX1A01");
        veiculo.setMarca("Teste");
        veiculo.setModelo("Modelo");
        veiculo.setAno(2024);
        veiculo = veiculoRepository.save(veiculo);
        Long veiculoId = veiculo.getId();

        Servico servico = new Servico();
        servico.setNome("Revisão hexagonal");
        servico.setPrecoAtual(new BigDecimal("125.00"));
        servico = servicoRepository.save(servico);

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
                .map(ordem -> ordem.getId())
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
