package com.novacomp.notifications.domain.model;

import com.novacomp.notifications.domain.model.metadata.NotificationMetadata;
import com.novacomp.notifications.domain.model.payload.NotificationPayload;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class Notification {
    UUID id;
    NotificationPayload payload;
    NotificationMetadata metadata;
    Instant createdAt;

    public static Notification of(NotificationPayload payload) {
        return Notification.builder()
                .id(UUID.randomUUID())
                .payload(payload)
                .createdAt(Instant.now())
                .build();
    }

    public Channel channel() {
        return payload.channel();
    }
}
