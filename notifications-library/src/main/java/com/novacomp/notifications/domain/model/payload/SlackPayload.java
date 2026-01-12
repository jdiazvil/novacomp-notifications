package com.novacomp.notifications.domain.model.payload;

import com.novacomp.notifications.domain.model.Channel;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class SlackPayload implements NotificationPayload{
    String channelName; // Ej: "#alerts" o "C123456"
    String message;

    @Override
    public Channel channel() {
        return Channel.SLACK;
    }

    @Override
    public String destination() {
        return channelName;
    }

}
