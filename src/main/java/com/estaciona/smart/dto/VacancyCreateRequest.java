package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VacancyCreateRequest(
        @NotBlank(message = "O número da vaga é obrigatório")
        @Size(max = 10, message = "O número da vaga deve ter no máximo 10 caracteres")
        String name,

        @NotNull(message = "O tipo da vaga é obrigatório")
        Type type
) {
}
