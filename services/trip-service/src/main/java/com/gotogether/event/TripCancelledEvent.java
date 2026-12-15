package com.gotogether.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripCancelledEvent {
    private UUID eventId;
    private String eventType;
    private Integer schemaVersion;
    private Instant occurredAt;
    private Payload payload;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Payload {
        private UUID tripId;
        private UUID tripCreatorId;
        private List<UUID> affectedRequesterIds;
    }
}