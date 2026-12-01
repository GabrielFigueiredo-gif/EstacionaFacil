package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VehicleCreateRequest(

        @NotBlank(message = "A placa é obrigatória")
        @Size(min = 7, max = 7, message = "A placa deve ter exatamente 7 caracteres")
        @Pattern(
                regexp = "^([A-Za-z]{3}[0-9]{4}|[A-Za-z]{3}[0-9][A-Za-z][0-9]{2})$",
                message = "Placa inválida. Use o padrão antigo (ABC1234) ou Mercosul (ABC1D23)"
        )
        String licensePlate,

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
