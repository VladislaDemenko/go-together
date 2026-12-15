package com.gotogether.listener;

import com.gotogether.event.*;
import com.gotogether.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "notification.request.created")
    public void onRequestCreated(JoinRequestCreatedEvent event) {
        notificationService.logNotification(
                event.getEventId(),
                "JoinRequestCreated",
                "requestId=" + event.getPayload().getRequestId()
                        + ", tripId=" + event.getPayload().getTripId()
                        + ", requesterId=" + event.getPayload().getRequesterId());
    }

    @RabbitListener(queues = "notification.request.approved")
    public void onRequestApproved(JoinRequestApprovedEvent event) {
        notificationService.logNotification(
                event.getEventId(),
                "JoinRequestApproved",
                "requestId=" + event.getPayload().getRequestId()
                        + ", tripId=" + event.getPayload().getTripId());
    }

    @RabbitListener(queues = "notification.request.rejected")
    public void onRequestRejected(JoinRequestRejectedEvent event) {
        notificationService.logNotification(
                event.getEventId(),
                "JoinRequestRejected",
                "requestId=" + event.getPayload().getRequestId()
                        + ", reason=" + event.getPayload().getReason());
    }

    @RabbitListener(queues = "notification.trip.cancelled")
    public void onTripCancelled(TripCancelledEvent event) {
        notificationService.logNotification(
                event.getEventId(),
                "TripCancelled",
                "tripId=" + event.getPayload().getTripId()
                        + ", creatorId=" + event.getPayload().getTripCreatorId());
    }
}