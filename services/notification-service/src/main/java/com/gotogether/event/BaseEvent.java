package com.gotogether.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseEvent {
    private UUID eventId;
    private String eventType;
    private Integer schemaVersion;
    private Instant occurredAt;
}