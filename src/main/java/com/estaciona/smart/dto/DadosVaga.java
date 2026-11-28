package com.estaciona.smart.dto;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;

public record DadosVaga(
        Long id,
        String nome,
        Type tipo,
        String status
) {
    public DadosVaga(Vacancy vaga) {
        this(vaga.getId(), vaga.getNome(), vaga.getTipo(), vaga.getStatus());
    }
}
