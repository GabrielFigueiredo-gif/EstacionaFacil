package com.estaciona.smart.services;

import com.estaciona.smart.dto.VehicleCreateRequest;
import com.estaciona.smart.dto.VehicleResponse;
import com.estaciona.smart.dto.VehicleUpdateRequest;
import com.estaciona.smart.entities.StatusStay;
import com.estaciona.smart.entities.Vehicle;
import com.estaciona.smart.infra.ConflictException;
import com.estaciona.smart.repository.StayRepository;
import com.estaciona.smart.repository.VehicleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final StayRepository stayRepository;
    private final VehicleRepository repository;

    @Transactional
    public VehicleResponse create(VehicleCreateRequest request) {
        String normalizedPlate = request.licensePlate().trim().toUpperCase();
        if (repository.existsByLicensePlateIgnoreCase(normalizedPlate)) {
            throw new ConflictException("Já existe um veículo cadastrado com esta placa");
        }
        Vehicle vehicle = new Vehicle(request);
        vehicle.setLicensePlate(normalizedPlate);
        return new VehicleResponse(repository.save(vehicle));
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return new VehicleResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public VehicleResponse findByLicensePlate(String licensePlate) {
        String normalizedPlate = licensePlate.trim().toUpperCase();
        Vehicle vehicle = repository.findByLicensePlateIgnoreCase(normalizedPlate)
                .orElseThrow(() -> new EntityNotFoundException("Veículo não encontrado para a placa informada"));
        return new VehicleResponse(vehicle);
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(VehicleResponse::new);
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleUpdateRequest request) {
        Vehicle vehicle = getOrThrow(id);
        if (request.type() != null && request.type() != vehicle.getType() && stayRepository.existsByVehicleIdAndStatus(id, StatusStay.ATIVA)){
            throw new ConflictException("Não é possível alterar o tipo de um veículo com permanência ativa");
        }
        vehicle.updateInfos(request);
        return new VehicleResponse(vehicle);
    }

     private Vehicle getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Veículo não encontrado"));
    }
}
