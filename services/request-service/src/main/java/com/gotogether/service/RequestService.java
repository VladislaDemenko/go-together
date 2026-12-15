package com.gotogether.service;

import com.gotogether.client.ProfileServiceClient;
import com.gotogether.client.TripServiceClient;
import com.gotogether.entity.JoinRequest;
import com.gotogether.event.JoinRequestApprovedEvent;
import com.gotogether.event.JoinRequestCreatedEvent;
import com.gotogether.event.JoinRequestRejectedEvent;
import com.gotogether.exception.RequestConflictException;
import com.gotogether.exception.RequestNotFoundException;
import com.gotogether.repository.JoinRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final JoinRequestRepository requestRepository;
    private final TripServiceClient tripServiceClient;
    private final ProfileServiceClient profileServiceClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public JoinRequest createRequest(UUID tripId, UUID requesterId, String comment) {
        profileServiceClient.getProfile(requesterId);

        try {
            tripServiceClient.reserveSeat(tripId);
        } catch (HttpClientErrorException.Conflict ex) {
            publishRejected(UUID.randomUUID(), tripId, requesterId, "TRIP_UNAVAILABLE");
            throw new RequestConflictException("Trip unavailable: no seats or cancelled");
        }

        JoinRequest request = JoinRequest.builder()
                .tripId(tripId)
                .requesterId(requesterId)
                .comment(comment)
                .status(JoinRequest.RequestStatus.PENDING)
                .createdAt(Instant.now())
                .build();

        JoinRequest saved = requestRepository.save(request);
        publishCreated(saved);
        return saved;
    }

    @Transactional
    public JoinRequest updateStatus(UUID requestId, String status) {
        JoinRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException(requestId.toString()));

        JoinRequest.RequestStatus newStatus = JoinRequest.RequestStatus.valueOf(status);
        request.setStatus(newStatus);
        JoinRequest saved = requestRepository.save(request);

        if (newStatus == JoinRequest.RequestStatus.REJECTED) {
            tripServiceClient.releaseSeat(saved.getTripId());
            publishRejected(saved.getId(), saved.getTripId(), saved.getRequesterId(), "CREATOR_REJECTED");
        } else {
            publishApproved(saved);
        }
        return saved;
    }

    private void publishCreated(JoinRequest request) {
        JoinRequestCreatedEvent event = JoinRequestCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("JoinRequestCreated")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(JoinRequestCreatedEvent.Payload.builder()
                        .requestId(request.getId())
                        .tripId(request.getTripId())
                        .requesterId(request.getRequesterId())
                        .tripCreatorId(UUID.randomUUID())
                        .build())
                .build();
        rabbitTemplate.convertAndSend("request.events", "request.created", event);
    }

    private void publishApproved(JoinRequest request) {
        JoinRequestApprovedEvent event = JoinRequestApprovedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("JoinRequestApproved")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(JoinRequestApprovedEvent.Payload.builder()
                        .requestId(request.getId())
                        .tripId(request.getTripId())
                        .requesterId(request.getRequesterId())
                        .build())
                .build();
        rabbitTemplate.convertAndSend("request.events", "request.approved", event);
    }

    private void publishRejected(UUID requestId, UUID tripId, UUID requesterId, String reason) {
        JoinRequestRejectedEvent event = JoinRequestRejectedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("JoinRequestRejected")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(JoinRequestRejectedEvent.Payload.builder()
                        .requestId(requestId)
                        .tripId(tripId)
                        .requesterId(requesterId)
                        .reason(reason)
                        .build())
                .build();
        rabbitTemplate.convertAndSend("request.events", "request.rejected", event);
    }
}