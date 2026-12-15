package com.gotogether.service;

import com.gotogether.entity.NotificationLog;
import com.gotogether.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationLogRepository repository;

    public void logNotification(UUID eventId, String eventType, String payload) {
        log.info("Notification [{}]: eventId={}, payload={}", eventType, eventId, payload);
        NotificationLog entry = NotificationLog.builder()
                .eventId(eventId)
                .eventType(eventType)
                .payload(payload)
                .channel("LOG")
                .sentAt(Instant.now())
                .status("SENT")
                .build();
        repository.save(entry);
    }
}