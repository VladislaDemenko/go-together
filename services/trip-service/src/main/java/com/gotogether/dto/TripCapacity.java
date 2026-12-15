package com.gotogether.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TripCapacity {
    private Integer availableSeats;
    private String status;
}