package com.estaciona.smart.repository;

import com.estaciona.smart.entities.TipoVaga;
import com.estaciona.smart.entities.Vaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    Optional<Vaga> findFirstByTipoAndStatus(TipoVaga tipo, String status);
    List<Vaga> findByStatus(String status);
}
