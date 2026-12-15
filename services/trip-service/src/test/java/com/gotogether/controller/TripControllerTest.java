package com.gotogether.controller;

import com.gotogether.dto.CreateTripRequest;
import com.gotogether.dto.TripPage;
import com.gotogether.entity.Trip;
import com.gotogether.exception.GlobalExceptionHandler;
import com.gotogether.exception.TripNotFoundException;
import com.gotogether.service.TripService;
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

@WebMvcTest(TripController.class)
@Import(GlobalExceptionHandler.class)
class TripControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TripService tripService;

    private Trip sampleTrip(UUID id) {
        return Trip.builder()
                .id(id)
                .creatorId(UUID.randomUUID())
                .fromLocation("A")
                .toLocation("B")
                .departureAt(Instant.parse("2026-12-20T08:30:00Z"))
                .availableSeats(2)
                .totalSeats(3)
                .status(Trip.TripStatus.ACTIVE)
                .build();
    }

    @Test
    void createTrip_returnsCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID tripId = UUID.randomUUID();
        Trip trip = sampleTrip(tripId);

        when(tripService.createTrip(eq(userId), any(CreateTripRequest.class))).thenReturn(trip);

        String body = """
                {
                  "fromLocation": "A",
                  "toLocation": "B",
                  "departureAt": "2026-12-20T08:30:00Z",
                  "totalSeats": 3,
                  "comment": "test"
                }
                """;

        mockMvc.perform(post("/api/v1/trips")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .header("X-User-Id", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(tripId.toString()))
                .andExpect(jsonPath("$.availableSeats").value(2));
    }

    @Test
    void getTrip_returnsOk() throws Exception {
        UUID tripId = UUID.randomUUID();
        when(tripService.getTrip(tripId)).thenReturn(sampleTrip(tripId));

        mockMvc.perform(get("/api/v1/trips/" + tripId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tripId.toString()));
    }

    @Test
    void getTrip_returnsNotFound() throws Exception {
        UUID tripId = UUID.randomUUID();
        when(tripService.getTrip(tripId)).thenThrow(new TripNotFoundException(tripId.toString()));

        mockMvc.perform(get("/api/v1/trips/" + tripId))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchTrips_returnsPage() throws Exception {
        UUID tripId = UUID.randomUUID();
        Trip trip = sampleTrip(tripId);

        when(tripService.searchTrips(null, null, null, 0, 20))
                .thenReturn(new TripPage(List.of(trip), 1, 0, 20));

        mockMvc.perform(get("/api/v1/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(tripId.toString()));
    }

    @Test
    void updateStatus_returnsOk() throws Exception {
        UUID tripId = UUID.randomUUID();
        Trip cancelled = sampleTrip(tripId);
        cancelled.setStatus(Trip.TripStatus.CANCELLED);

        when(tripService.updateStatus(tripId, "CANCELLED")).thenReturn(cancelled);

        mockMvc.perform(patch("/api/v1/trips/" + tripId + "/status")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}