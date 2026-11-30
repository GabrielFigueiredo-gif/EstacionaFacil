package com.estaciona.smart.controller;

import com.estaciona.smart.dto.VacancyCreateRequest;
import com.estaciona.smart.dto.VacancyResponse;
import com.estaciona.smart.dto.VacancyUpdateRequest;
import com.estaciona.smart.entities.StatusVacancy;
import com.estaciona.smart.services.VacancyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/vagas")
@RequiredArgsConstructor
public class VacancyController {
    private final VacancyService service;

    @PostMapping
    public ResponseEntity<VacancyResponse> create(@RequestBody @Valid VacancyCreateRequest request, UriComponentsBuilder uriBuilder){
        VacancyResponse response = service.create(request);
        var uri = uriBuilder.path("/vagas/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(uri).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<VacancyResponse> findById(@PathVariable Long id){
        return ResponseEntity.ok(service.findById(id));
    }
    @GetMapping
    public ResponseEntity<Page<VacancyResponse>> list(
            @RequestParam(required = false) StatusVacancy status,
            @RequestParam(name = "ativo", defaultValue = "true") boolean active,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(service.list(status, active, pageable));
    }
    @PutMapping("/{id}")
    public ResponseEntity<VacancyResponse> update(@PathVariable Long id, @RequestBody @Valid VacancyUpdateRequest request){
        return ResponseEntity.ok(service.update(id,request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id){
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reactivate(@PathVariable Long id){
        service.reactivate(id);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/obstruir")
    public ResponseEntity<Void> obstruct(@PathVariable Long id){
        service.obstruct(id);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/desobstruir")
    public ResponseEntity<Void> unobstruct(@PathVariable Long id){
        service.unobstruct(id);
        return ResponseEntity.noContent().build();
    }

}
