package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StayEntryRequest(
        @NotBlank(message = "A placa é obrigatória")
        @Pattern(regexp = "^[A-Za-z]{3}[0-9][A-Za-z0-9][0-9]{2}$",
                message = "Placa inválida (use ABC1234 ou ABC1D23)")
        String licensePlate,

        // só usados se o veículo ainda não estiver cadastrado
        @Size(max = 20, message = "A marca deve ter no máximo 20 caracteres")
        String make,

        @Size(max = 30, message = "O modelo deve ter no máximo 30 caracteres")
        String model,
        Type type,

        @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
        String observation
) {}