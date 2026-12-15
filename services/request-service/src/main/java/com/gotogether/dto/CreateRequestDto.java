package com.gotogether.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateRequestDto {
    private UUID tripId;
    private String comment;
}