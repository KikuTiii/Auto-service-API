package com.example.autoserviceapi;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.Usuario;
import com.example.autoserviceapi.domain.enums.PapelUsuario;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.security.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
class SecurityJwtIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void loginEmiteJwtValidoEProtegeRotasAdministrativas() throws Exception {
        usuarioRepository.save(new Usuario("admin-security-test", passwordEncoder.encode("SenhaForteTeste123!"),
                PapelUsuario.ADMIN, null));

        String token = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin-security-test","password":"SenhaForteTeste123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String accessToken = JsonPath.read(token, "$.accessToken");

        mockMvc.perform(get("/clientes").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void clienteAutenticadoNaoAcessaOperacaoAdministrativa() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setNome("Cliente security test");
        cliente.setTipoDocumento(TipoDocumento.CPF);
        cliente.setDocumento("52998224725");
        cliente = clienteRepository.save(cliente);
        usuarioRepository.save(new Usuario("cliente-security-test", passwordEncoder.encode("SenhaForteTeste123!"),
                PapelUsuario.CLIENTE, cliente));

        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"cliente-security-test","password":"SenhaForteTeste123!"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String accessToken = JsonPath.read(response, "$.accessToken");

        mockMvc.perform(get("/clientes").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void credenciaisInvalidasRetornam401() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"inexistente\",\"password\":\"senha-incorreta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerExpõeOpenApiEEsquemaBearerComoPublico() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/clientes'].get.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/auth/login'].post.security").doesNotExist());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
