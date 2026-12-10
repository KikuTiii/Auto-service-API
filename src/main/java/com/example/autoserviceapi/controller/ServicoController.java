package com.example.autoserviceapi.controller;

import com.example.autoserviceapi.dto.servico.AtualizarServicoRequest;
import com.example.autoserviceapi.dto.servico.CriarServicoRequest;
import com.example.autoserviceapi.dto.servico.ServicoResponse;
import com.example.autoserviceapi.dto.servico.TempoMedioServicoResponse;
import com.example.autoserviceapi.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/servicos")
@Tag(name = "Serviços")
@SecurityRequirement(name = "bearerAuth")
public class ServicoController {

    private final ServicoService servicoService;

    public ServicoController(ServicoService servicoService) {
        this.servicoService = servicoService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ServicoResponse cadastrar(@Valid @RequestBody CriarServicoRequest request) {
        return servicoService.cadastrar(request);
    }

    @GetMapping
    public List<ServicoResponse> listar() {
        return servicoService.listar();
    }

    @GetMapping("/tempos-medios")
    @Operation(summary = "Consultar tempo médio de execução por serviço",
            description = "Retorna a média em minutos e a quantidade de execuções finalizadas registradas para cada serviço.")
    public List<TempoMedioServicoResponse> consultarTemposMedios() {
        return servicoService.consultarTemposMedios();
    }

    @GetMapping("/{id}")
    public ServicoResponse buscarPorId(@PathVariable Long id) {
        return servicoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarServicoRequest request) {
        return servicoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        servicoService.deletar(id);
    }
}
