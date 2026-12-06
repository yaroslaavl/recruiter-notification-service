package org.yaroslaavl.notificationservice.dto;

import java.util.UUID;

public record EventDto(
        UUID eventID,
        NotificationDto notification
) { }
