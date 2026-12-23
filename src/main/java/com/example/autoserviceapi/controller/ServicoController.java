package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.application.port.in.servico.AtualizarServicoCommand;
import com.example.autoserviceapi.application.port.in.servico.AtualizarServicoUseCase;
import com.example.autoserviceapi.application.port.in.servico.BuscarServicoPorIdUseCase;
import com.example.autoserviceapi.application.port.in.servico.CadastrarServicoCommand;
import com.example.autoserviceapi.application.port.in.servico.CadastrarServicoUseCase;
import com.example.autoserviceapi.application.port.in.servico.ConsultarTemposMediosUseCase;
import com.example.autoserviceapi.application.port.in.servico.DeletarServicoUseCase;
import com.example.autoserviceapi.application.port.in.servico.ListarServicosUseCase;
import com.example.autoserviceapi.application.port.in.servico.ServicoDetalhe;
import com.example.autoserviceapi.dto.servico.AtualizarServicoRequest;
import com.example.autoserviceapi.dto.servico.CriarServicoRequest;
import com.example.autoserviceapi.dto.servico.ServicoResponse;
import com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@Transactional
@RequestMapping("/servicos")
@Tag(name = "Serviços")
@SecurityRequirement(name = "bearerAuth")
public class ServicoController {

    private final CadastrarServicoUseCase cadastrarServicoUseCase;
    private final ListarServicosUseCase listarServicosUseCase;
    private final ConsultarTemposMediosUseCase consultarTemposMediosUseCase;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;
    private final AtualizarServicoUseCase atualizarServicoUseCase;
    private final DeletarServicoUseCase deletarServicoUseCase;

    public ServicoController(
            CadastrarServicoUseCase cadastrarServicoUseCase,
            ListarServicosUseCase listarServicosUseCase,
            ConsultarTemposMediosUseCase consultarTemposMediosUseCase,
            BuscarServicoPorIdUseCase buscarServicoPorIdUseCase,
            AtualizarServicoUseCase atualizarServicoUseCase,
            DeletarServicoUseCase deletarServicoUseCase
    ) {
        this.cadastrarServicoUseCase = cadastrarServicoUseCase;
        this.listarServicosUseCase = listarServicosUseCase;
        this.consultarTemposMediosUseCase = consultarTemposMediosUseCase;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
        this.atualizarServicoUseCase = atualizarServicoUseCase;
        this.deletarServicoUseCase = deletarServicoUseCase;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ServicoResponse cadastrar(@Valid @RequestBody CriarServicoRequest request) {
        return paraResponse(cadastrarServicoUseCase.cadastrar(
                new CadastrarServicoCommand(request.nome(), request.precoAtual())));
    }

    @Transactional(readOnly = true)
    @GetMapping
    public List<ServicoResponse> listar() {
        return listarServicosUseCase.listarServicos().stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @GetMapping("/tempos-medios")
    @Operation(summary = "Consultar tempo médio de execução por serviço",
            description = "Retorna a média em minutos e a quantidade de execuções finalizadas registradas para cada serviço.")
    public List<TempoMedioServicoResponse> consultarTemposMedios() {
        return consultarTemposMediosUseCase.consultarTemposMedios().stream()
                .map(tempo -> new TempoMedioServicoResponse(
                        tempo.servicoId(),
                        tempo.nomeServico(),
                        tempo.tempoMedioMinutos(),
                        tempo.quantidadeExecucoes()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    @GetMapping("/{id}")
    public ServicoResponse buscarPorId(@PathVariable Long id) {
        return paraResponse(buscarServicoPorIdUseCase.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarServicoRequest request) {
        return paraResponse(atualizarServicoUseCase.atualizar(
                new AtualizarServicoCommand(id, request.nome(), request.precoAtual())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        deletarServicoUseCase.deletar(id);
    }

    private ServicoResponse paraResponse(ServicoDetalhe servico) {
        return new ServicoResponse(servico.servicoId(), servico.nome(), servico.precoAtual());
    }
}
