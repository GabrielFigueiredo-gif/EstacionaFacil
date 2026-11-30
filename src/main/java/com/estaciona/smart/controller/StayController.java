package com.estaciona.smart.controller;

import com.estaciona.smart.dto.*;
import com.estaciona.smart.entities.StatusStay;
import com.estaciona.smart.services.StayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/permanencias")
@RequiredArgsConstructor
public class StayController {

    private final StayService service;

    @PostMapping("/entrada")
    public ResponseEntity<StayResponse> enter(@RequestBody @Valid StayEntryRequest request,
                                              UriComponentsBuilder uriBuilder) {
        StayResponse response = service.enter(request);
        var uri = uriBuilder.path("/permanencias/{id}").buildAndExpand(response.ticket()).toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @PatchMapping("/{placa}/saida")
    public ResponseEntity<StayExitResponse> exit(@PathVariable("placa") String licensePlate,
                                                 @RequestBody(required = false) @Valid StayExitRequest request) {
        return ResponseEntity.ok(service.exit(licensePlate, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StayResponse> updateObservation(@PathVariable Long id,
                                                          @RequestBody @Valid StayUpdateRequest request) {
        return ResponseEntity.ok(service.updateObservation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<StayResponse>> list(
            @RequestParam(required = false) StatusStay status,
            @RequestParam(name = "placa", required = false) String licensePlate,
            @PageableDefault(size = 10, sort = "dateStart", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(service.list(status, licensePlate, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StayResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }
}