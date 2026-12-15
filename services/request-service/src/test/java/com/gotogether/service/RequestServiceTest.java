package com.gotogether.service;

import com.gotogether.client.ProfileServiceClient;
import com.gotogether.client.TripServiceClient;
import com.gotogether.entity.JoinRequest;
import com.gotogether.exception.RequestConflictException;
import com.gotogether.repository.JoinRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private JoinRequestRepository requestRepository;

    @Mock
    private TripServiceClient tripServiceClient;

    @Mock
    private ProfileServiceClient profileServiceClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private RequestService requestService;

}