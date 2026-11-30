package com.estaciona.smart.repository;

import com.estaciona.smart.entities.StatusVacancy;
import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {

    boolean existsByName(String name);

    Page<Vacancy> findAllByActiveAndStatus(boolean active, StatusVacancy status, Pageable pageable);

    Page<Vacancy> findAllByActive(boolean active, Pageable pageable);

    // Lock: duas entradas simultâneas não pegam a mesma vaga
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Vacancy> findFirstByActiveTrueAndStatusAndTypeOrderByNameAsc(StatusVacancy status, Type type);
}