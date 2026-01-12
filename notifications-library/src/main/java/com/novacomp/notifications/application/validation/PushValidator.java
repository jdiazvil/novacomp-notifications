package com.novacomp.notifications.application.validation;

import com.novacomp.notifications.application.exception.NotificationValidationException;
import com.novacomp.notifications.domain.model.payload.PushPayload;

public class PushValidator implements NotificationValidator<PushPayload>{
    @Override
    public void validate(PushPayload payload) {
        if (payload == null) throw new NotificationValidationException("PushPayload es null");
        if (payload.getDeviceToken() == null || payload.getDeviceToken().isBlank())
            throw new NotificationValidationException("Device token es obligatorio");
        if (payload.getTitle() == null || payload.getTitle().isBlank())
            throw new NotificationValidationException("Title es obligatorio para Push");
        if (payload.getBody() == null || payload.getBody().isBlank())
            throw new NotificationValidationException("Body es obligatorio para Push");
    }
}
