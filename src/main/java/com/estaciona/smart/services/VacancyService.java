package com.estaciona.smart.services;

import com.estaciona.smart.dto.VacancyCreateRequest;
import com.estaciona.smart.dto.VacancyResponse;
import com.estaciona.smart.dto.VacancyUpdateRequest;
import com.estaciona.smart.entities.StatusVacancy;
import com.estaciona.smart.entities.Type;
import com.estaciona.smart.entities.Vacancy;
import com.estaciona.smart.infra.ConflictException;
import com.estaciona.smart.repository.VacancyRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VacancyService {
    private final VacancyRepository repository;

    @Transactional
    public VacancyResponse create(VacancyCreateRequest request) {
        String name = Vacancy.normalizeName(request.name());
        if (repository.existsByName(name)){
            throw new ConflictException("Já existe uma vaga com este nome");
        }
        Vacancy vacancy = repository.save(new Vacancy(request));
        return new VacancyResponse(vacancy);
    }
    @Transactional(readOnly = true)
    public VacancyResponse findById(Long id){
        return new VacancyResponse(getOrThrow(id));
    }
    @Transactional(readOnly = true)
    public Page<VacancyResponse> list(StatusVacancy status, boolean active, Pageable pageable){
        Page<Vacancy> page = (status == null)
                ? repository.findAllByActive(active, pageable)
                : repository.findAllByActiveAndStatus(active, status, pageable);
        return page.map(VacancyResponse::new);
    }
    @Transactional
    public VacancyResponse update(Long id, VacancyUpdateRequest request) {
        Vacancy vacancy = getOrThrowForUpdate(id);
        String name = Vacancy.normalizeName(request.name());
        if(!vacancy.getName().equals(name) && repository.existsByName(name)){
            throw new ConflictException("Já existe uma vaga com este nome");
        }
        vacancy.updateInfos(request);
        return new VacancyResponse(vacancy);
    }
    @Transactional
    public void deactivate(Long id) {
        getOrThrowForUpdate(id).deactivate();
    }
    @Transactional
    public void reactivate(Long id) {
        getOrThrowForUpdate(id).reactivate();
    }
    @Transactional
    public void obstruct(Long id) {
        getOrThrowForUpdate(id).obstruct();
    }
    @Transactional
    public void unobstruct(Long id) {
        getOrThrowForUpdate(id).unobstruct();
    }
    @Transactional
    public Vacancy reserveFor(Type vehicleType) {
        Optional<Vacancy> found = repository.findFirstByActiveTrueAndStatusAndTypeOrderByNameAsc(StatusVacancy.LIVRE, vehicleType);
        if (found.isEmpty() && vehicleType == Type.ELETRICO) {
            found = repository.findFirstByActiveTrueAndStatusAndTypeOrderByNameAsc(StatusVacancy.LIVRE, Type.CONVENCIONAL);
        }
        Vacancy vacancy = found.orElseThrow(() -> new ConflictException("Não há vaga livre para este tipo de veículo"));
        return vacancy;
    }
    private Vacancy getOrThrow(Long id){
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Vaga não encontrada"));
    }
    private Vacancy getOrThrowForUpdate(Long id){
        return repository.findByIdForUpdate(id).orElseThrow(() -> new EntityNotFoundException("Vaga não encontrada"));
    }
}
