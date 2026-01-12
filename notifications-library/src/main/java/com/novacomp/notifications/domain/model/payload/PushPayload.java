package com.novacomp.notifications.domain.model.payload;

import com.novacomp.notifications.domain.model.Channel;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class PushPayload implements NotificationPayload{
    String deviceToken;
    String title;
    String body;

    @Override
    public Channel channel() {
        return Channel.PUSH;
    }

    @Override
    public String destination() {
        return deviceToken;
    }
}
