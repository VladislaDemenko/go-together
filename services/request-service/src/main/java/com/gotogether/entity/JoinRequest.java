package com.gotogether.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "join_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JoinRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID tripId;
    private UUID requesterId;
    private String comment;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    private Instant createdAt;

    public enum RequestStatus { PENDING, APPROVED, REJECTED }
}