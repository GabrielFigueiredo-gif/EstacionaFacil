package com.estaciona.smart.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StayExitRequest(
        @PositiveOrZero(message = "O consumo não pode ser negativo")
        @Digits(integer = 8, fraction = 2, message = "Consumo inválido (máximo 2 casas decimais)")
        BigDecimal kwhConsumed,   // só usado em vaga elétrica

        @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
        String observation
) {}