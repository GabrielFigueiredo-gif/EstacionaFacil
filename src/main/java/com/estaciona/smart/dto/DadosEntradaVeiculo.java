package com.estaciona.smart.dto;

import com.estaciona.smart.entities.TipoVaga;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DadosEntradaVeiculo(
        @NotBlank(message = "A marca é obrigatória")
        String marca,

        @NotBlank(message = "O modelo é obrigatório")
        String modelo,

        @NotBlank(message = "A placa é obrigatória")
        String placa,

        @NotNull(message = "O tipo do veículo (MOTO, CARRO ou EV) é obrigatório")
        TipoVaga tipo
) {
}
