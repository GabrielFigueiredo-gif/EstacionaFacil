package com.estaciona.smart.repository;

import com.estaciona.smart.entities.StatusVacancy;
import com.estaciona.smart.entities.Vacancy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    boolean existsByName(String name);
    Page<Vacancy> findAllByActiveAndStatus(boolean active,StatusVacancy status,Pageable pageable);
    Page<Vacancy> findAllByActive(boolean active, Pageable pageable);

}
