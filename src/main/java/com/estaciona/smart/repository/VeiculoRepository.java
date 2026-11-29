//package com.estaciona.smart.repository;
//
//import com.estaciona.smart.entities.Vehicle;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//import java.util.Optional;
//
//public interface VeiculoRepository extends JpaRepository<Vehicle, Long> {
//
//    List<Vehicle> findByPlacaIgnoreCase(String placa);
//
//    boolean existsByPlacaIgnoreCaseAndHorarioSaidaIsNull(String placa);
//
//    Optional<Vehicle> findByIdAndHorarioSaidaIsNull(Long id);
//}
