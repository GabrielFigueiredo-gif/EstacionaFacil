package com.estaciona.smart.controller;

import com.estaciona.smart.dto.VehicleCreateRequest;
import com.estaciona.smart.dto.VehicleResponse;
import com.estaciona.smart.dto.VehicleUpdateRequest;
import com.estaciona.smart.services.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("veiculos")
@RequiredArgsConstructor

public class VehicleController {

    private final VehicleService service;

    @PostMapping
    public ResponseEntity<VehicleResponse> create(
            @RequestBody @Valid VehicleCreateRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        VehicleResponse response = service.create(request);
        var uri = uriBuilder.path("veiculos/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/placa/{licensePlate}")
    public ResponseEntity<VehicleResponse> findByLicensePlate(@PathVariable String licensePlate) {
        return ResponseEntity.ok(service.findByLicensePlate(licensePlate));
    }

    @GetMapping
    public ResponseEntity<Page<VehicleResponse>> list(
            @PageableDefault(size = 10, sort = "licensePlate")Pageable pageable
    ) {
        return ResponseEntity.ok(service.list(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> update(
            @PathVariable Long id,
            @RequestBody @Valid VehicleUpdateRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
