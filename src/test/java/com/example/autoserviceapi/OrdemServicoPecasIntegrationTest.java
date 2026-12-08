package com.example.autoserviceapi;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.OrdemServico;
import com.example.autoserviceapi.domain.PecaInsumo;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.domain.enums.StatusOrdemServico;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.domain.enums.TipoPecaInsumo;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.OrdemServicoRepository;
import com.example.autoserviceapi.repository.PecaInsumoRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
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
    private MockMvc mockMvc;

    @Test
    @Transactional
    @WithMockUser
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
    }
}
