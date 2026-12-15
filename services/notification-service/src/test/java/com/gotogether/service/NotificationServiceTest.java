package com.gotogether.service;

import com.gotogether.entity.NotificationLog;
import com.gotogether.repository.NotificationLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationLogRepository repository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void logNotification_savesEntry() {
        UUID eventId = UUID.randomUUID();
        notificationService.logNotification(eventId, "JoinRequestCreated", "payload");

        ArgumentCaptor<NotificationLog> captor = ArgumentCaptor.forClass(NotificationLog.class);
        verify(repository).save(captor.capture());

        NotificationLog saved = captor.getValue();
        assertEquals(eventId, saved.getEventId());
        assertEquals("JoinRequestCreated", saved.getEventType());
        assertEquals("SENT", saved.getStatus());
        assertNotNull(saved.getSentAt());
    }
}