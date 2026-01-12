package com.novacomp.notifications.domain.model.payload;

import com.novacomp.notifications.domain.model.Channel;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class SmsPayload implements NotificationPayload{
    String phoneNumber;
    String message;

    @Override
    public Channel channel() {
        return Channel.SMS;
    }

    @Override
    public String destination() {
        return phoneNumber;
    }
}
