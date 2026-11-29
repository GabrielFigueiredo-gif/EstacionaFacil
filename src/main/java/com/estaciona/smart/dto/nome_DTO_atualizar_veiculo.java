package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record nome_DTO_atualizar_veiculo(

        @NotBlank(message = "A marca é obrigatória")
        String marca,

        @NotBlank(message = "O modelo é obrigatório")
        String modelo,

        @NotNull(message = "O tipo do veículo (MOTO, CONVENCIONAL ou ELETRICO) é obrigatório")
        Type tipo
) {
}
