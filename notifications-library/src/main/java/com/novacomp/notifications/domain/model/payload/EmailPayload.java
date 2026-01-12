package com.novacomp.notifications.domain.model.payload;

import com.novacomp.notifications.domain.model.Channel;
import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.List;

@Value
@Builder(toBuilder = true)
public class EmailPayload implements NotificationPayload {
    String to;
    String subject;
    String body;

    String from;

    @Singular("cc")
    List<String> cc;

    @Singular("bcc")
    List<String> bcc;

    @Override
    public Channel channel() {
        return Channel.EMAIL;
    }

    @Override
    public String destination() {
        return to;
    }
}
