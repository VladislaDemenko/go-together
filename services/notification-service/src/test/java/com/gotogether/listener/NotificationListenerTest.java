package com.gotogether.listener;

import com.gotogether.event.JoinRequestCreatedEvent;
import com.gotogether.event.JoinRequestRejectedEvent;
import com.gotogether.event.TripCancelledEvent;
import com.gotogether.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationListenerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationListener listener;

    @Test
    void onRequestCreated_callsService() {
        UUID eventId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        JoinRequestCreatedEvent event = JoinRequestCreatedEvent.builder()
                .eventId(eventId)
                .eventType("JoinRequestCreated")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(JoinRequestCreatedEvent.Payload.builder()
                        .requestId(requestId)
                        .tripId(UUID.randomUUID())
                        .requesterId(UUID.randomUUID())
                        .tripCreatorId(UUID.randomUUID())
                        .build())
                .build();

        listener.onRequestCreated(event);

        verify(notificationService).logNotification(
                eq(eventId), eq("JoinRequestCreated"), contains(requestId.toString()));
    }

    @Test
    void onRequestRejected_callsService() {
        UUID eventId = UUID.randomUUID();
        JoinRequestRejectedEvent event = JoinRequestRejectedEvent.builder()
                .eventId(eventId)
                .eventType("JoinRequestRejected")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(JoinRequestRejectedEvent.Payload.builder()
                        .requestId(UUID.randomUUID())
                        .tripId(UUID.randomUUID())
                        .requesterId(UUID.randomUUID())
                        .reason("TRIP_UNAVAILABLE")
                        .build())
                .build();

        listener.onRequestRejected(event);

        verify(notificationService).logNotification(
                eq(eventId), eq("JoinRequestRejected"), contains("TRIP_UNAVAILABLE"));
    }

    @Test
    void onTripCancelled_callsService() {
        UUID eventId = UUID.randomUUID();
        TripCancelledEvent event = TripCancelledEvent.builder()
                .eventId(eventId)
                .eventType("TripCancelled")
                .schemaVersion(1)
                .occurredAt(Instant.now())
                .payload(TripCancelledEvent.Payload.builder()
                        .tripId(UUID.randomUUID())
                        .tripCreatorId(UUID.randomUUID())
                        .affectedRequesterIds(List.of())
                        .build())
                .build();

        listener.onTripCancelled(event);

        verify(notificationService).logNotification(
                eq(eventId), eq("TripCancelled"), contains("tripId"));
    }
}