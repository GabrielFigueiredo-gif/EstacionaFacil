package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.Size;

public record VehicleUpdateRequest(

        @Size(max = 20, message = "A marca deve ter no máximo 20 caracteres")
        String make,

        @Size(max = 30, message = "O modelo deve ter no máximo 30 caracteres")
        String model,

        Type type
) {
}
