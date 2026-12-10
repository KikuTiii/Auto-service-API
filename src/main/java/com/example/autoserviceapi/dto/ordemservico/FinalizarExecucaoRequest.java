package com.example.autoserviceapi.dto.ordemservico;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record FinalizarExecucaoRequest(
        @NotEmpty List<@NotNull @Valid DuracaoServicoRequest> servicos
) {
    public record DuracaoServicoRequest(
            @NotNull @Positive Long itemServicoId,
            @NotNull @Positive Integer duracaoMinutos
    ) {}
}
