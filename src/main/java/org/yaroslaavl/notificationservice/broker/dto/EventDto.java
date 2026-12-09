package org.yaroslaavl.notificationservice.broker.dto;

import java.util.UUID;

public record EventDto(
        UUID eventID,
        NotificationDto notification
) { }