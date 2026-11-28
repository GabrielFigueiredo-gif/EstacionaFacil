package com.estaciona.smart.repository;

import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vacancy, Long> {

    Optional<Vacancy> findFirstByTipoAndStatus(Type tipo, String status);
    List<Vacancy> findByStatus(String status);
}
