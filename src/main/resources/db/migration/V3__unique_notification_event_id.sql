ALTER TABLE notification_data.notification
    ADD CONSTRAINT uk_notification_event_id UNIQUE (event_id);
