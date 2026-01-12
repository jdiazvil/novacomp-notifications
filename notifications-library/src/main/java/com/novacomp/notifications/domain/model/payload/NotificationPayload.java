package com.novacomp.notifications.domain.model.payload;

import com.novacomp.notifications.domain.model.Channel;

public interface NotificationPayload {
    Channel channel();
    String destination();
}
