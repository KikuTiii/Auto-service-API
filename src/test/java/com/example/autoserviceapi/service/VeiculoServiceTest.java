package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.Veiculo;
import com.example.autoserviceapi.dto.veiculo.AtualizarVeiculoRequest;
import com.example.autoserviceapi.dto.veiculo.CriarVeiculoRequest;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.exception.PlacaDuplicadaException;
import com.example.autoserviceapi.exception.PlacaInvalidaException;
import com.example.autoserviceapi.exception.VeiculoNaoEncontradoException;
import com.example.autoserviceapi.exception.VeiculoVinculadoAOrdemException;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.repository.VeiculoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

class VeiculoServiceTest {

    private VeiculoRepository veiculoRepository;
    private ClienteRepository clienteRepository;
    private VeiculoService service;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        veiculoRepository = mock(VeiculoRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        service = new VeiculoService(veiculoRepository, clienteRepository);
        cliente = new Cliente();
        cliente.setId(7L);
        cliente.setNome("Cliente teste");
    }

    @Test
    void cadastraNormalizandoPlacaAntigaECamposDeTexto() {
        when(clienteRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.existsByPlaca("ABC1234")).thenReturn(false);
        when(veiculoRepository.saveAndFlush(any(Veiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.cadastrar(new CriarVeiculoRequest(7L, " abc-1234 ", " Fiat ", " Uno ", 2020));

        assertEquals("ABC1234", response.placa());
        assertEquals("Fiat", response.marca());
        assertEquals("Uno", response.modelo());
        assertEquals(7L, response.clienteId());
        verify(veiculoRepository).saveAndFlush(any(Veiculo.class));
    }

    @Test
    void cadastraPlacaMercosulERejeitaFormatoInvalido() {
        when(clienteRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.existsByPlaca("ABC1D23")).thenReturn(false);
        when(veiculoRepository.saveAndFlush(any(Veiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals("ABC1D23", service.cadastrar(
                new CriarVeiculoRequest(7L, "abc1d23", "Fiat", "Argo", 2024)).placa());
        clearInvocations(clienteRepository);
        assertThrows(PlacaInvalidaException.class, () -> service.cadastrar(
                new CriarVeiculoRequest(7L, "ABC-12", "Fiat", "Argo", 2024)));
        verify(clienteRepository, never()).findByIdAndAtivoTrue(7L);
    }

    @Test
    void cadastroFalhaQuandoClienteNaoExisteOuPlacaJaExiste() {
        when(clienteRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.empty());
        assertThrows(ClienteNaoEncontradoException.class, () -> service.cadastrar(
                new CriarVeiculoRequest(7L, "ABC1234", "Fiat", "Uno", 2020)));

        when(clienteRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.existsByPlaca("ABC1234")).thenReturn(true);
        assertThrows(PlacaDuplicadaException.class, () -> service.cadastrar(
                new CriarVeiculoRequest(7L, "ABC1234", "Fiat", "Uno", 2020)));
        verify(veiculoRepository, never()).saveAndFlush(any(Veiculo.class));
    }

    @Test
    void converteViolacaoDeUnicidadeEPropagaOutrasViolacoesAoSalvar() {
        when(clienteRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(cliente));
        when(veiculoRepository.existsByPlaca("ABC1234")).thenReturn(false);
        when(veiculoRepository.saveAndFlush(any(Veiculo.class))).thenThrow(dataIntegrity("uq_veiculo_placa"));

        assertThrows(PlacaDuplicadaException.class, () -> service.cadastrar(
                new CriarVeiculoRequest(7L, "ABC1234", "Fiat", "Uno", 2020)));

        var erroBanco = dataIntegrity("outra_constraint");
        when(veiculoRepository.saveAndFlush(any(Veiculo.class))).thenThrow(erroBanco);
        assertEquals(erroBanco, assertThrows(DataIntegrityViolationException.class, () -> service.cadastrar(
                new CriarVeiculoRequest(7L, "ABC1234", "Fiat", "Uno", 2020))));
    }

    @Test
    void buscaListaETrataVeiculoAusente() {
        Veiculo veiculo = veiculo("ABC1234");
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.findAll()).thenReturn(List.of(veiculo));

        assertEquals("ABC1234", service.buscarPorId(1L).placa());
        assertEquals(1, service.listar().size());

        when(veiculoRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(VeiculoNaoEncontradoException.class, () -> service.buscarPorId(2L));
    }

    @Test
    void atualizaPlacaEPermiteManterAPlacaAtual() {
        Veiculo veiculo = veiculo("ABC1234");
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.saveAndFlush(any(Veiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.atualizar(1L, new AtualizarVeiculoRequest("abc1d23", " Honda ", " Civic ", 2023));
        assertEquals("ABC1D23", response.placa());
        assertEquals("Honda", response.marca());

        clearInvocations(veiculoRepository);
        service.atualizar(1L, new AtualizarVeiculoRequest("ABC1D23", "Honda", "Civic", 2023));
        verify(veiculoRepository, never()).existsByPlaca(any());
    }

    @Test
    void atualizacaoRejeitaPlacaDuplicadaInvalidaOuVeiculoAusente() {
        Veiculo veiculo = veiculo("ABC1234");
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo));
        when(veiculoRepository.findById(2L)).thenReturn(Optional.empty());
        when(veiculoRepository.existsByPlaca("XYZ9876")).thenReturn(true);

        assertThrows(PlacaDuplicadaException.class, () -> service.atualizar(
                1L, new AtualizarVeiculoRequest("XYZ9876", "Ford", "Ka", 2019)));
        assertThrows(PlacaInvalidaException.class, () -> service.atualizar(
                1L, new AtualizarVeiculoRequest("inválida", "Ford", "Ka", 2019)));
        assertThrows(VeiculoNaoEncontradoException.class, () -> service.atualizar(
                2L, new AtualizarVeiculoRequest("XYZ9876", "Ford", "Ka", 2019)));
    }

    @Test
    void deletaVeiculoETraduzViolacaoDeChaveEstrangeira() {
        Veiculo veiculo = veiculo("ABC1234");
        when(veiculoRepository.findById(1L)).thenReturn(Optional.of(veiculo));
        service.deletar(1L);
        verify(veiculoRepository).delete(veiculo);
        verify(veiculoRepository).flush();

        doThrow(dataIntegrity("fk_os_veiculo_cliente")).when(veiculoRepository).flush();
        assertThrows(VeiculoVinculadoAOrdemException.class, () -> service.deletar(1L));

        var erroBanco = dataIntegrity("outra_constraint");
        doThrow(erroBanco).when(veiculoRepository).flush();
        assertEquals(erroBanco, assertThrows(DataIntegrityViolationException.class, () -> service.deletar(1L)));
    }

    @Test
    void deletarFalhaQuandoVeiculoNaoExiste() {
        when(veiculoRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(VeiculoNaoEncontradoException.class, () -> service.deletar(404L));
    }

    private Veiculo veiculo(String placa) {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(1L);
        veiculo.setCliente(cliente);
        veiculo.setPlaca(placa);
        veiculo.setMarca("Fiat");
        veiculo.setModelo("Uno");
        veiculo.setAno(2020);
        return veiculo;
    }

    private DataIntegrityViolationException dataIntegrity(String constraint) {
        var hibernateViolation = new ConstraintViolationException(
                "constraint violation", new SQLException("duplicate"), constraint);
        return new DataIntegrityViolationException("database constraint violation", hibernateViolation);
    }
}
