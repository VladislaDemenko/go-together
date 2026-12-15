package com.gotogether.dto;

import com.gotogether.entity.Trip;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class TripPage {
    private List<Trip> content;
    private long totalElements;
    private int page;
    private int size;
}