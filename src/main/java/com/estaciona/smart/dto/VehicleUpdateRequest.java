package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VehicleUpdateRequest(

        @Size(max = 20, message = "A marca deve ter no máximo 20 caracteres")
        @Pattern(regexp = "(?s).*\\S.*", message = "A marca não pode ser vazia")
        String make,

        @Size(max = 30, message = "O modelo deve ter no máximo 30 caracteres")
        @Pattern(regexp = "(?s).*\\S.*", message = "O modelo não pode ser vazio")
        String model,

        Type type
) {
}
