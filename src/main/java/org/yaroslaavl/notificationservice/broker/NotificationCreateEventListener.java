package org.yaroslaavl.notificationservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.yaroslaavl.eventcontract.avro.NotificationEvent;
import org.yaroslaavl.notificationservice.service.NotificationService;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationCreateEventListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${kafka.topics.user-notification}")
    public void handleUserEmailMessage(NotificationEvent event) {
        processMessage(event);
    }

    @KafkaListener(topics = "${kafka.topics.recruiting-notification}")
    public void handleUserInAppMessage(NotificationEvent event) {
        processMessage(event);
    }

    @KafkaListener(topics = "${kafka.topics.communication-notification}")
    public void handleCommunicationEmailMessage(NotificationEvent event) {
        processMessage(event);
    }

    private void processMessage(NotificationEvent event) {
        UUID eventId = UUID.fromString(event.getEventID());
        log.info("Received {} notification", event.getNotification().getNotificationType());

        if (notificationService.checkIfExists(eventId)) {
            log.warn("Notification already processed");
            return;
        }

        try {
            notificationService.create(event.getNotification(), eventId);
        } catch (DataIntegrityViolationException e) {
            if (isDuplicateEvent(e)) {
                log.info("Notification event {} already processed", event.getEventID());
                return;
            }
            throw e;
        } catch (Exception e) {
            log.error("Failed to process {} notification: {}", event.getNotification().getNotificationType(), e.getMessage(), e);
            throw e;
        }
    }

    private boolean isDuplicateEvent(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && "23505".equals(violation.getSQLState())
                    && "uk_notification_event_id".equals(violation.getConstraintName())) {
                return true;
            }
        }
        return false;
    }
}
