package com.example.autoserviceapi;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItem;

@SpringBootTest(properties = "app.security.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class CadastrosEstoqueIntegrationTest {
    @Autowired private MockMvc mockMvc;

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void cadastraClienteVeiculoServicoEAbreOsComValorDoCatalogo() throws Exception {
        String clienteJson = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cliente fluxo","tipoDocumento":"CPF","documento":"52998224725"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoDocumento").value("CPF"))
                .andReturn().getResponse().getContentAsString();
        Number clienteId = JsonPath.read(clienteJson, "$.clienteId");

        mockMvc.perform(get("/clientes/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cliente fluxo"));
        mockMvc.perform(patch("/clientes/{id}", clienteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cliente atualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cliente atualizado"));

        String veiculoJson = mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%d,"placa":"abc-1234","marca":"Fiat","modelo":"Uno","ano":2018}
                                """.formatted(clienteId.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placa").value("ABC1234"))
                .andReturn().getResponse().getContentAsString();
        Number veiculoId = JsonPath.read(veiculoJson, "$.veiculoId");
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%d,"placa":"ABC-1234","marca":"Fiat","modelo":"Uno","ano":2018}
                                """.formatted(clienteId.longValue())))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%d,"placa":"inválida","marca":"Fiat","modelo":"Uno","ano":2018}
                                """.formatted(clienteId.longValue())))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/veiculos/{id}", veiculoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.veiculoId").value(veiculoId.intValue()))
                .andExpect(jsonPath("$.clienteId").value(clienteId.intValue()))
                .andExpect(jsonPath("$.placa").value("ABC1234"));
        mockMvc.perform(get("/veiculos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].veiculoId", hasItem(veiculoId.intValue())));
        mockMvc.perform(put("/veiculos/{id}", veiculoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"placa":"ABC1D23","marca":"Fiat","modelo":"Uno atualizado","ano":2019}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.placa").value("ABC1D23"))
                .andExpect(jsonPath("$.modelo").value("Uno atualizado"))
                .andExpect(jsonPath("$.clienteId").value(clienteId.intValue()));
        mockMvc.perform(put("/veiculos/{id}", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"placa":"XYZ1234","marca":"Fiat","modelo":"Uno","ano":2019}
                                """))
                .andExpect(status().isNotFound());
        String outroVeiculoJson = mockMvc.perform(post("/veiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteId":%d,"placa":"DEF1234","marca":"Ford","modelo":"Ka","ano":2020}
                                """.formatted(clienteId.longValue())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number outroVeiculoId = JsonPath.read(outroVeiculoJson, "$.veiculoId");
        mockMvc.perform(put("/veiculos/{id}", veiculoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"placa":"DEF1234","marca":"Fiat","modelo":"Uno","ano":2019}
                                """))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/veiculos/{id}", outroVeiculoId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/veiculos/{id}", outroVeiculoId))
                .andExpect(status().isNotFound());

        String servicoJson = mockMvc.perform(post("/servicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Troca de óleo\",\"precoAtual\":120.50}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number servicoId = JsonPath.read(servicoJson, "$.servicoId");

        mockMvc.perform(get("/servicos/{id}", servicoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicoId").value(servicoId.intValue()))
                .andExpect(jsonPath("$.nome").value("Troca de óleo"));
        mockMvc.perform(get("/servicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].servicoId", hasItem(servicoId.intValue())));
        mockMvc.perform(get("/servicos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        String servicoRemovivelJson = mockMvc.perform(post("/servicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Serviço sem OS\",\"precoAtual\":50.00}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number servicoRemovivelId = JsonPath.read(servicoRemovivelJson, "$.servicoId");
        mockMvc.perform(delete("/servicos/{id}", servicoRemovivelId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/servicos/{id}", servicoRemovivelId))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/servicos/{id}", servicoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Troca de óleo e filtro\",\"precoAtual\":145.75}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precoAtual").value(145.75));
        mockMvc.perform(put("/servicos/{id}", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Serviço inexistente\",\"precoAtual\":1.00}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/ordens-servico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tipoDocumento":"CPF","documento":"52998224725","veiculoId":%d,"servicoIds":[%d]}
                                """.formatted(veiculoId.longValue(), servicoId.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RECEBIDA"))
                .andExpect(jsonPath("$.servicos.length()").value(1))
                .andExpect(jsonPath("$.servicos[0].precoUnitarioAplicado").value(145.75))
                .andExpect(jsonPath("$.valorTotal").value(145.75));

        mockMvc.perform(delete("/veiculos/{id}", veiculoId))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/veiculos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/servicos/{id}", servicoId))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/clientes/{id}", clienteId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/clientes/{id}", clienteId))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "ADMIN")
    void estoquePermiteEntradaESaidaMasImpedeSaldoNegativoEODelecaoComSaldo() throws Exception {
        String pecaJson = mockMvc.perform(post("/pecas-insumos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Filtro teste estoque","tipo":"PECA","precoAtual":32.40}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantidadeEstoque").value(0))
                .andReturn().getResponse().getContentAsString();
        Number pecaId = JsonPath.read(pecaJson, "$.pecaInsumoId");

        mockMvc.perform(get("/pecas-insumos/{id}", pecaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Filtro teste estoque"));
        mockMvc.perform(get("/pecas-insumos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].pecaInsumoId", hasItem(pecaId.intValue())));
        mockMvc.perform(get("/pecas-insumos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/pecas-insumos/{id}", pecaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Filtro atualizado","tipo":"INSUMO","precoAtual":35.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Filtro atualizado"))
                .andExpect(jsonPath("$.tipo").value("INSUMO"))
                .andExpect(jsonPath("$.quantidadeEstoque").value(0));
        mockMvc.perform(put("/pecas-insumos/{id}", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Inexistente","tipo":"PECA","precoAtual":10.00}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/pecas-insumos/{id}/estoque/entradas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantidade\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(5));
        mockMvc.perform(post("/pecas-insumos/{id}/estoque/entradas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":2147483647}"))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/pecas-insumos/{id}/estoque/entradas", Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":1}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/pecas-insumos/{id}/estoque/saidas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":0}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/pecas-insumos/{id}/estoque/saidas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantidade\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(2));

        mockMvc.perform(post("/pecas-insumos/{id}/estoque/saidas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantidade\":3}"))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/pecas-insumos/{id}", pecaId))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/pecas-insumos/{id}/estoque/saidas", pecaId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantidade\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeEstoque").value(0));
        mockMvc.perform(delete("/pecas-insumos/{id}", pecaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/pecas-insumos/{id}", pecaId))
                .andExpect(status().isNotFound());
    }
}
