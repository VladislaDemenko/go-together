package com.gotogether.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class CreateTripRequest {
    private String fromLocation;
    private String toLocation;
    private Instant departureAt;
    private Integer totalSeats;
    private String comment;
}