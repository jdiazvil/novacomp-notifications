package com.novacomp.notifications.application.validation;

import com.novacomp.notifications.application.exception.NotificationValidationException;
import com.novacomp.notifications.domain.model.payload.SlackPayload;

public class SlackValidator implements NotificationValidator<SlackPayload>{
    @Override
    public void validate(SlackPayload payload) {
        if (payload == null) throw new NotificationValidationException("SlackPayload es null");
        if (payload.getChannelName() == null || payload.getChannelName().isBlank()) {
            throw new NotificationValidationException("Slack channelName es obligatorio");
        }
        if (payload.getMessage() == null || payload.getMessage().isBlank()) {
            throw new NotificationValidationException("Slack message es obligatorio");
        }
    }
}
