package org.yaroslaavl.notificationservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.yaroslaavl.notificationservice.dto.EventDto;
import org.yaroslaavl.notificationservice.service.NotificationService;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationCreateEventListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queues.user.name}", containerFactory = "rabbitListenerContainerFactory")
    public void handleUserEmailMessage(EventDto event) {
        processMessage(event, "email");
    }

    @RabbitListener(queues = "${rabbitmq.queues.recruiting.name}", containerFactory = "rabbitListenerContainerFactory")
    public void handleUserInAppMessage(EventDto event) {
        processMessage(event, "in-app");
    }

    @RabbitListener(queues = "${rabbitmq.queues.communication.name}", containerFactory = "rabbitListenerContainerFactory")
    public void handleCommunicationEmailMessage(EventDto event) {
        processMessage(event, "email");
    }

    private void processMessage(EventDto event, String channel) {
        log.info("Received {} notification", channel);

        if (notificationService.checkIfExists(event.eventID())) {
            log.warn("Notification already processed");
            return;
        }

        try {
            notificationService.create(event.notification(), event.eventID());
        } catch (DataIntegrityViolationException e) {
            if (isDuplicateEvent(e)) {
                log.info("Notification event {} already processed", event.eventID());
                return;
            }
            throw e;
        } catch (Exception e) {
            log.error("Failed to process {} notification: {}", channel, e.getMessage(), e);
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
