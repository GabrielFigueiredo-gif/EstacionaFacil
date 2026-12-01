package com.estaciona.smart.repository;

import com.estaciona.smart.entities.StatusStay;
import com.estaciona.smart.entities.Stay;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StayRepository extends JpaRepository<Stay, Long> {
    boolean existsByVehicleIdAndStatus(Long vehicleId, StatusStay status);

    boolean existsByVehicleLicensePlateIgnoreCaseAndStatus(String licensePlate, StatusStay status);

    Optional<Stay> findByVehicleLicensePlateIgnoreCaseAndStatus(String licensePlate, StatusStay status);

    Page<Stay> findAllByStatus(StatusStay status, Pageable pageable);

    Page<Stay> findAllByVehicleLicensePlateIgnoreCase(String licensePlate, Pageable pageable);

    Page<Stay> findAllByVehicleLicensePlateIgnoreCaseAndStatus(String licensePlate, StatusStay status, Pageable pageable);
}
