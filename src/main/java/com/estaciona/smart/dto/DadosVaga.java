package com.estaciona.smart.dto;

import com.estaciona.smart.entities.TipoVaga;
import com.estaciona.smart.entities.Vaga;

public record DadosVaga(
        Long id,
        String nome,
        TipoVaga tipo,
        String status
) {
    public DadosVaga(Vaga vaga) {
        this(vaga.getId(), vaga.getNome(), vaga.getTipo(), vaga.getStatus());
    }
}
