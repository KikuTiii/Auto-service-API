package com.example.autoserviceapi.dto.ordemservico;

import com.example.autoserviceapi.domain.enums.TipoDocumento;
import jakarta.validation.constraints.*;

import java.util.List;

public record AbrirOrdemServicoRequest(
        @NotNull TipoDocumento tipoDocumento,
        @NotBlank @Size(max = 18) String documento,
        @NotNull @Positive Long veiculoId,
        @NotEmpty List<@NotNull @Positive Long> servicoIds
) {
}
