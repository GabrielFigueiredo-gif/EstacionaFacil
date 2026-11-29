package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record nome_DTO_cadastrar_vaga(
        @NotBlank(message = "O número da vaga é obrigatório")
        String numero,

        @NotNull(message = "O tipo da vaga é obrigatório")
        Type tipo
) {
}
