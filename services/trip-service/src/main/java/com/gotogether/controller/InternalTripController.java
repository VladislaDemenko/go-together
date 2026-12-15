package com.gotogether.controller;

import com.gotogether.dto.TripCapacity;
import com.gotogether.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/trips")
@RequiredArgsConstructor
public class InternalTripController {

    private final TripService tripService;

    @GetMapping("/{id}/capacity")
    public ResponseEntity<TripCapacity> getCapacity(@PathVariable UUID id) {
        return ResponseEntity.ok(tripService.getCapacity(id));
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<Void> reserve(@PathVariable UUID id) {
        tripService.reserveSeat(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> release(@PathVariable UUID id) {
        tripService.releaseSeat(id);
        return ResponseEntity.ok().build();
    }
}