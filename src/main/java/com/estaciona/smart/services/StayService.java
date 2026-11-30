package com.estaciona.smart.services;

import com.estaciona.smart.dto.*;
import com.estaciona.smart.entities.*;
import com.estaciona.smart.infra.ConflictException;
import com.estaciona.smart.repository.StayRepository;
import com.estaciona.smart.repository.VacancyRepository;
import com.estaciona.smart.repository.VehicleRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StayService {

    private final StayRepository stayRepository;
    private final VehicleRepository vehicleRepository;
    private final VacancyRepository vacancyRepository;
    private final CalculadoraDeValor calculadora;

    @Transactional
    public StayResponse enter(StayEntryRequest request) {
        String plate = normalize(request.licensePlate());

        if (stayRepository.existsByVehicleLicensePlateIgnoreCaseAndStatus(plate, StatusStay.ATIVA)) {
            throw new ConflictException("Este veículo já possui uma permanência ativa");
        }

        Vehicle vehicle = vehicleRepository.findByLicensePlateIgnoreCase(plate)
                .orElseGet(() -> createVehicle(plate, request));

        Vacancy vacancy = reserveVacancy(vehicle.getType());

        Stay stay = stayRepository.save(new Stay(vehicle, vacancy, request.observation()));
        return new StayResponse(stay);
    }

    @Transactional
    public StayExitResponse exit(String licensePlate, StayExitRequest request) {
        StayExitRequest data = (request != null) ? request : new StayExitRequest(null, null);

        Stay stay = stayRepository
                .findByVehicleLicensePlateIgnoreCaseAndStatus(normalize(licensePlate), StatusStay.ATIVA)
                .orElseThrow(() -> new EntityNotFoundException("Nenhuma permanência ativa para esta placa"));

        Vacancy vacancy = stay.getVacancy();
        boolean electricVacancy = vacancy.getType() == Type.ELETRICO;

        if (electricVacancy && data.kwhConsumed() == null)
            throw new IllegalArgumentException("Informe o kWh consumido: a vaga da permanência é elétrica");
        if (!electricVacancy && data.kwhConsumed() != null)
            throw new IllegalArgumentException("O kWh só pode ser informado em vaga elétrica");

        LocalDateTime end = LocalDateTime.now();
        CalculadoraDeValor.Result result = calculadora.calcular(
                stay.getDateStart(), end, stay.getVehicle().getType(), vacancy.getType(), data.kwhConsumed());

        stay.finish(end, data.kwhConsumed(), result.costParking(), result.costCharging(),
                result.total(), data.observation());
        return new StayExitResponse(stay, result.chargedHours());
    }

    @Transactional
    public StayResponse updateObservation(Long id, StayUpdateRequest request) {
        Stay stay = getOrThrow(id);
        stay.updateObservation(request.observation());
        return new StayResponse(stay);
    }

    @Transactional
    public void cancel(Long id) {
        getOrThrow(id).cancel();
    }

    @Transactional(readOnly = true)
    public StayResponse findById(Long id) {
        return new StayResponse(getOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<StayResponse> list(StatusStay status, String licensePlate, Pageable pageable) {
        String plate = (licensePlate == null || licensePlate.isBlank()) ? null : normalize(licensePlate);

        Page<Stay> page;
        if (plate != null && status != null) {
            page = stayRepository.findAllByVehicleLicensePlateIgnoreCaseAndStatus(plate, status, pageable);
        } else if (plate != null) {
            page = stayRepository.findAllByVehicleLicensePlateIgnoreCase(plate, pageable);   // histórico da placa
        } else if (status != null) {
            page = stayRepository.findAllByStatus(status, pageable);
        } else {
            page = stayRepository.findAllByStatus(StatusStay.ATIVA, pageable);               // padrão: só as ativas
        }
        return page.map(StayResponse::new);
    }

    // Elétrico prefere vaga ELETRICO e, se não houver, usa CONVENCIONAL.
    // Os demais só usam vaga do próprio tipo.
    private Vacancy reserveVacancy(Type vehicleType) {
        List<Type> options = (vehicleType == Type.ELETRICO)
                ? List.of(Type.ELETRICO, Type.CONVENCIONAL)
                : List.of(vehicleType);

        for (Type type : options) {
            var found = vacancyRepository
                    .findFirstByActiveTrueAndStatusAndTypeOrderByNameAsc(StatusVacancy.LIVRE, type);
            if (found.isPresent()) return found.get();
        }
        throw new ConflictException("Não há vaga disponível para este tipo de veículo");
    }

    private Vehicle createVehicle(String plate, StayEntryRequest request) {
        if (request.make() == null || request.make().isBlank()
                || request.model() == null || request.model().isBlank()
                || request.type() == null) {
            throw new IllegalArgumentException("Veículo não cadastrado: informe marca, modelo e tipo");
        }
        VehicleCreateRequest data = new VehicleCreateRequest(
                plate, request.make().trim(), request.model().trim(), request.type());
        return vehicleRepository.save(new Vehicle(data));
    }

    private Stay getOrThrow(Long id) {
        return stayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Permanência não encontrada"));
    }

    private String normalize(String plate) {
        return plate.trim().toUpperCase();
    }
}