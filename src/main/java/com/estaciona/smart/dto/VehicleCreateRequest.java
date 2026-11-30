package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleCreateRequest(

        @NotBlank(message = "A placa é obrigatória")
        String licensePlate,

        @NotBlank(message = "A marca é obrigatória")
        String make,

        @NotBlank(message = "O modelo é obrigatório")
        String model,

        @NotNull(message = "O tipo do veículo (MOTO, CONVENCIONAL ou ELETRICO) é obrigatório")
        Type type
) {

}
