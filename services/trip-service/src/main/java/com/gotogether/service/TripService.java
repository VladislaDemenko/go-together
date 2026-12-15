package com.gotogether.service;

import com.gotogether.dto.CreateTripRequest;
import com.gotogether.dto.TripCapacity;
import com.gotogether.dto.TripPage;
import com.gotogether.entity.Trip;
import com.gotogether.event.TripCancelledEvent;
import com.gotogether.exception.TripNotFoundException;
import com.gotogether.exception.TripUnavailableException;
import com.gotogether.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Trip createTrip(UUID creatorId, CreateTripRequest request) {
        Trip trip = Trip.builder()
                .creatorId(creatorId)
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .departureAt(request.getDepartureAt())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .comment(request.getComment())
                .status(Trip.TripStatus.ACTIVE)
                .build();

        Trip saved = tripRepository.save(trip);
        redisTemplate.opsForValue().set("trip:" + saved.getId(), saved);
        return saved;
    }

    public TripPage searchTrips(String from, String to, LocalDate date, int page, int size) {
        List<Trip> all = tripRepository.findAll();
        List<Trip> filtered = all.stream()
                .filter(t -> t.getStatus() == Trip.TripStatus.ACTIVE)
                .filter(t -> from == null || t.getFromLocation().contains(from))
                .filter(t -> to == null || t.getToLocation().contains(to))
                .filter(t -> date == null || t.getDepartureAt().atZone(ZoneOffset.UTC).toLocalDate().equals(date))
                .toList();

        int start = Math.min(page * size, filtered.size());
        int end = Math.min(start + size, filtered.size());
        return new TripPage(filtered.subList(start, end), filtered.size(), page, size);
    }

    public Trip getTrip(UUID id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new TripNotFoundException(id.toString()));
    }

    @Transactional
    public Trip updateStatus(UUID id, String status) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new TripNotFoundException(id.toString()));
        trip.setStatus(Trip.TripStatus.valueOf(status));
        Trip saved = tripRepository.save(trip);

        if (saved.getStatus() == Trip.TripStatus.CANCELLED) {
            publishTripCancelled(saved);
        }
        return saved;
    }

    public TripCapacity getCapacity(UUID id) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new TripNotFoundException(id.toString()));
        return new TripCapacity(trip.getAvailableSeats(), trip.getStatus().name());
    }

    @Transactional
    public void reserveSeat(UUID tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException(tripId.toString()));

        if (trip.getStatus() != Trip.TripStatus.ACTIVE) {
            throw new TripUnavailableException("Trip is not active");
        }
        if (trip.getAvailableSeats() <= 0) {
            throw new TripUnavailableException("No seats available");
        }

        trip.setAvailableSeats(trip.getAvailableSeats() - 1);
        tripRepository.save(trip);
    }

    @Transactional
    public void releaseSeat(UUID tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new TripNotFoundException(tripId.toString()));
        trip.setAvailableSeats(Math.min(trip.getAvailableSeats() + 1, trip.getTotalSeats()));
        tripRepository.save(trip);
    }

    private void publishTripCancelled(Trip trip) {
        TripCancelledEvent event = TripCancelledEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("TripCancelled")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(TripCancelledEvent.Payload.builder()
                        .tripId(trip.getId())
                        .tripCreatorId(trip.getCreatorId())
                        .affectedRequesterIds(List.of())
                        .build())
                .build();
        rabbitTemplate.convertAndSend("trip.events", "trip.cancelled", event);
    }
}