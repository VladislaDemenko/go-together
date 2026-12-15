package com.gotogether.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class TripServiceClient {

    private final RestClient restClient;

    public TripServiceClient(@Value("${services.trip.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void reserveSeat(UUID tripId) {
        restClient.post()
                .uri("/internal/v1/trips/{id}/reserve", tripId)
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseSeat(UUID tripId) {
        restClient.post()
                .uri("/internal/v1/trips/{id}/release", tripId)
                .retrieve()
                .toBodilessEntity();
    }
}