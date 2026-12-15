package com.gotogether.controller;

import com.gotogether.entity.JoinRequest;
import com.gotogether.exception.GlobalExceptionHandler;
import com.gotogether.repository.JoinRequestRepository;
import com.gotogether.service.RequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RequestController.class)
@Import(GlobalExceptionHandler.class)
class RequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RequestService requestService;

    @MockBean
    private JoinRequestRepository repository;

    @Test
    void create_returnsCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID tripId = UUID.randomUUID();
        JoinRequest created = JoinRequest.builder()
                .id(UUID.randomUUID())
                .tripId(tripId)
                .requesterId(userId)
                .status(JoinRequest.RequestStatus.PENDING)
                .createdAt(Instant.now())
                .build();

        when(requestService.createRequest(eq(tripId), eq(userId), eq("hi"))).thenReturn(created);

        mockMvc.perform(post("/api/v1/requests")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tripId\":\"" + tripId + "\",\"comment\":\"hi\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void list_returnsPage() throws Exception {
        UUID userId = UUID.randomUUID();
        JoinRequest request = JoinRequest.builder()
                .id(UUID.randomUUID())
                .tripId(UUID.randomUUID())
                .requesterId(userId)
                .status(JoinRequest.RequestStatus.PENDING)
                .createdAt(Instant.now())
                .build();

        when(repository.findAll()).thenReturn(List.of(request));
        when(repository.count()).thenReturn(1L);

        mockMvc.perform(get("/api/v1/requests")
                        .header("X-User-Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void updateStatus_returnsOk() throws Exception {
        UUID requestId = UUID.randomUUID();
        JoinRequest updated = JoinRequest.builder()
                .id(requestId)
                .tripId(UUID.randomUUID())
                .requesterId(UUID.randomUUID())
                .status(JoinRequest.RequestStatus.APPROVED)
                .build();

        when(requestService.updateStatus(requestId, "APPROVED")).thenReturn(updated);

        mockMvc.perform(patch("/api/v1/requests/" + requestId + "/status")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}