package com.novacomp.notifications.application.ports.out;

import com.novacomp.notifications.domain.model.payload.NotificationPayload;

public interface NotificationGateway<T extends NotificationPayload> {
    String providerName();
    String send(T payload);
}
