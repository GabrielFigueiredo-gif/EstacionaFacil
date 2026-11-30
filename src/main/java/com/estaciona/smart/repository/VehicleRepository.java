package com.estaciona.smart.repository;

import com.estaciona.smart.entities.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByLicensePlateIgnoreCase(String licensePlate);

    Optional<Vehicle> findByLicensePlateIgnoreCase(String licensePlate);
}
