package com.estaciona.smart.dto;

import com.estaciona.smart.entities.StatusVacancy;
import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;

public record VacancyResponse(
        Long id,
        String name,
        Type type,
        StatusVacancy status,
        Boolean active
) {
    public VacancyResponse(Vacancy vacancy) {
        this(vacancy.getId(), vacancy.getName(), vacancy.getType(), vacancy.getStatus(), vacancy.getActive());
    }
}
