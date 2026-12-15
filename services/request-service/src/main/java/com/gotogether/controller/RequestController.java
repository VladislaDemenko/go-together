package com.gotogether.controller;

import com.gotogether.dto.CreateRequestDto;
import com.gotogether.dto.RequestPage;
import com.gotogether.dto.UpdateStatusDto;
import com.gotogether.entity.JoinRequest;
import com.gotogether.repository.JoinRequestRepository;
import com.gotogether.service.RequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;
    private final JoinRequestRepository repository;

    @PostMapping
    public ResponseEntity<JoinRequest> create(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader("X-User-Id") String userId,
            @RequestBody CreateRequestDto dto) {
        JoinRequest created = requestService.createRequest(
                dto.getTripId(), UUID.fromString(userId), dto.getComment());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<RequestPage> list(
            @RequestParam(required = false) String status,
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(new RequestPage(repository.findAll(), repository.count()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<JoinRequest> updateStatus(
            @PathVariable UUID id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody UpdateStatusDto dto) {
        return ResponseEntity.ok(requestService.updateStatus(id, dto.getStatus()));
    }
}