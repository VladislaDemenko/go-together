package com.gotogether.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trips")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID creatorId;
    private String fromLocation;
    private String toLocation;
    private Instant departureAt;
    private Integer availableSeats;
    private Integer totalSeats;
    private String comment;

    @Enumerated(EnumType.STRING)
    private TripStatus status;

    public enum TripStatus { ACTIVE, CANCELLED, COMPLETED }
}