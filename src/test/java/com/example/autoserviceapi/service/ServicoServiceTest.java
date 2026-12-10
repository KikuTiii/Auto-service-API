package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Servico;
import com.example.autoserviceapi.dto.servico.AtualizarServicoRequest;
import com.example.autoserviceapi.dto.servico.CriarServicoRequest;
import com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse;
import com.example.autoserviceapi.exception.ServicoNaoEncontradoException;
import com.example.autoserviceapi.exception.ServicoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.ItemServicoOsRepository;
import com.example.autoserviceapi.repository.ServicoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServicoServiceTest {

    private ServicoRepository servicoRepository;
    private ItemServicoOsRepository itemServicoOsRepository;
    private ServicoService service;

    @BeforeEach
    void setUp() {
        servicoRepository = mock(ServicoRepository.class);
        itemServicoOsRepository = mock(ItemServicoOsRepository.class);
        service = new ServicoService(servicoRepository, itemServicoOsRepository);
    }

    @Test
    void consultaTempoMedioECrudBasico() {
        when(itemServicoOsRepository.consultarTemposMedios()).thenReturn(List.of());
        assertEquals(List.of(), service.consultarTemposMedios());

        when(servicoRepository.save(any(Servico.class))).thenAnswer(invocation -> {
            Servico servico = invocation.getArgument(0);
            servico.setId(5L);
            return servico;
        });
        var cadastrado = service.cadastrar(new CriarServicoRequest(" Revisão ", new BigDecimal("90.00")));
        assertEquals(5L, cadastrado.servicoId());
        assertEquals("Revisão", cadastrado.nome());

        Servico servico = servico(5L);
        when(servicoRepository.findAll()).thenReturn(List.of(servico));
        when(servicoRepository.findById(5L)).thenReturn(Optional.of(servico));
        assertEquals(1, service.listar().size());
        assertEquals("Troca de óleo", service.buscarPorId(5L).nome());

        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ServicoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void atualizaServicoEInformaQuandoNaoExiste() {
        Servico servico = servico(5L);
        when(servicoRepository.findOneById(5L)).thenReturn(Optional.of(servico));
        when(servicoRepository.findOneById(99L)).thenReturn(Optional.empty());

        var response = service.atualizar(5L,
                new AtualizarServicoRequest(" Freios ", new BigDecimal("125.50")));
        assertEquals("Freios", response.nome());
        assertEquals(new BigDecimal("125.50"), response.precoAtual());
        assertThrows(ServicoNaoEncontradoException.class, () -> service.atualizar(99L,
                new AtualizarServicoRequest("Freios", new BigDecimal("125.50"))));
    }

    @Test
    void deletaServicoSemVinculoERecusaServicoVinculado() {
        Servico servico = servico(5L);
        when(servicoRepository.findOneById(5L)).thenReturn(Optional.of(servico));
        when(itemServicoOsRepository.existsByServico_Id(5L)).thenReturn(false);
        service.deletar(5L);

        when(itemServicoOsRepository.existsByServico_Id(5L)).thenReturn(true);
        assertThrows(ServicoVinculadoAOrdemException.class, () -> service.deletar(5L));
        when(servicoRepository.findOneById(99L)).thenReturn(Optional.empty());
        assertThrows(ServicoNaoEncontradoException.class, () -> service.deletar(99L));
    }

    @Test
    void traduzViolacaoDeChaveEstrangeiraAoDeletarEPropagaOutrasViolacoes() {
        Servico servico = servico(5L);
        when(servicoRepository.findOneById(5L)).thenReturn(Optional.of(servico));
        when(itemServicoOsRepository.existsByServico_Id(5L)).thenReturn(false);

        doThrow(dataIntegrity("item_servico_os_servico_id_fkey")).when(servicoRepository).flush();
        assertThrows(ServicoVinculadoAOrdemException.class, () -> service.deletar(5L));

        var erroBanco = dataIntegrity("outra_constraint");
        doThrow(erroBanco).when(servicoRepository).flush();
        assertEquals(erroBanco, assertThrows(DataIntegrityViolationException.class, () -> service.deletar(5L)));
    }

    private Servico servico(Long id) {
        Servico servico = new Servico();
        servico.setId(id);
        servico.setNome("Troca de óleo");
        servico.setPrecoAtual(new BigDecimal("100.00"));
        return servico;
    }

    private DataIntegrityViolationException dataIntegrity(String constraint) {
        var hibernateViolation = new ConstraintViolationException(
                "constraint violation", new SQLException("foreign key"), constraint);
        return new DataIntegrityViolationException("database constraint violation", hibernateViolation);
    }
}
