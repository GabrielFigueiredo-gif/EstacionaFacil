package com.estaciona.smart.repository;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    boolean existsByName(String name);
    Page<Vacancy> findAllByActiveTrue(Pageable pageable);
}
