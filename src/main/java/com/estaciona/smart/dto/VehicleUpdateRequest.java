package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehicleUpdateRequest(

        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 20, message = "A marca deve ter no máximo 20 caracteres")
        String make,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 30, message = "O modelo deve ter no máximo 30 caracteres")
        String model,

        @NotNull(message = "O tipo do veículo (MOTO, CONVENCIONAL ou ELETRICO) é obrigatório")
        Type type
) {
}
