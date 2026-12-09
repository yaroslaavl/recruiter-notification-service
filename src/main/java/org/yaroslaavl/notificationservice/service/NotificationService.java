package org.yaroslaavl.notificationservice.service;

import org.springframework.data.domain.Pageable;
import org.yaroslaavl.notificationservice.broker.dto.NotificationDto;
import org.yaroslaavl.notificationservice.database.entity.Notification;
import org.yaroslaavl.notificationservice.dto.NotificationShortDto;
import org.yaroslaavl.notificationservice.dto.PageShortDto;

import java.util.UUID;

public interface NotificationService {

    Notification create(NotificationDto notificationDto, UUID eventId);

    boolean checkIfExists(UUID eventId);

    PageShortDto<NotificationShortDto> mine(String userKeyId, Pageable pageable);
}
