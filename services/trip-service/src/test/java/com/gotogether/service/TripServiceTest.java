package com.gotogether.service;

import com.gotogether.dto.CreateTripRequest;
import com.gotogether.entity.Trip;
import com.gotogether.exception.TripNotFoundException;
import com.gotogether.exception.TripUnavailableException;
import com.gotogether.repository.TripRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepository;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private TripService tripService;

    @Test
    void createTrip_setsAvailableSeatsAndCaches() {
        UUID creator = UUID.randomUUID();
        CreateTripRequest request = new CreateTripRequest();
        request.setFromLocation("A");
        request.setToLocation("B");
        request.setDepartureAt(Instant.now());
        request.setTotalSeats(3);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> {
            Trip t = inv.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        Trip result = tripService.createTrip(creator, request);

        assertEquals(3, result.getAvailableSeats());
        assertEquals(Trip.TripStatus.ACTIVE, result.getStatus());
        verify(valueOperations).set(anyString(), any(Trip.class));
    }

    @Test
    void reserveSeat_decrementsAvailable() {
        UUID id = UUID.randomUUID();
        Trip trip = Trip.builder()
                .id(id)
                .availableSeats(2)
                .totalSeats(3)
                .status(Trip.TripStatus.ACTIVE)
                .build();

        when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        tripService.reserveSeat(id);

        assertEquals(1, trip.getAvailableSeats());
        verify(tripRepository).save(trip);
    }

    @Test
    void reserveSeat_throwsWhenNoSeats() {
        UUID id = UUID.randomUUID();
        Trip trip = Trip.builder()
                .id(id)
                .availableSeats(0)
                .totalSeats(3)
                .status(Trip.TripStatus.ACTIVE)
                .build();

        when(tripRepository.findById(id)).thenReturn(Optional.of(trip));

        assertThrows(TripUnavailableException.class, () -> tripService.reserveSeat(id));
        verify(tripRepository, never()).save(any());
    }

    @Test
    void reserveSeat_throwsWhenCancelled() {
        UUID id = UUID.randomUUID();
        Trip trip = Trip.builder()
                .id(id)
                .availableSeats(2)
                .totalSeats(3)
                .status(Trip.TripStatus.CANCELLED)
                .build();

        when(tripRepository.findById(id)).thenReturn(Optional.of(trip));

        assertThrows(TripUnavailableException.class, () -> tripService.reserveSeat(id));
    }

    @Test
    void releaseSeat_incrementsAvailable() {
        UUID id = UUID.randomUUID();
        Trip trip = Trip.builder()
                .id(id)
                .availableSeats(1)
                .totalSeats(3)
                .status(Trip.TripStatus.ACTIVE)
                .build();

        when(tripRepository.findById(id)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(Trip.class))).thenAnswer(inv -> inv.getArgument(0));

        tripService.releaseSeat(id);

        assertEquals(2, trip.getAvailableSeats());
    }

    @Test
    void getTrip_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(tripRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(TripNotFoundException.class, () -> tripService.getTrip(id));
    }
}