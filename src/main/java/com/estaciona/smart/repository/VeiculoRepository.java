package com.estaciona.smart.repository;

import com.estaciona.smart.entities.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    List<Veiculo> findByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndHorarioSaidaIsNull(String placa);

    Optional<Veiculo> findByIdAndHorarioSaidaIsNull(Long id);
}
