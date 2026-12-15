package com.gotogether.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ProfileServiceClient {

    private final RestClient restClient;

    public ProfileServiceClient(@Value("${services.profile.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public void getProfile(UUID id) {
        restClient.get()
                .uri("/internal/v1/profiles/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}