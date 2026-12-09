package org.yaroslaavl.notificationservice.broker.dto;

import java.util.UUID;

public record NotificationEventDto(
        UUID eventID,
        NotificationDto notification
) { }