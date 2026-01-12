package com.novacomp.notifications.application.validation;

import com.novacomp.notifications.application.exception.NotificationValidationException;
import com.novacomp.notifications.domain.model.payload.SmsPayload;

import java.util.regex.Pattern;

public class SmsValidator implements NotificationValidator<SmsPayload>{
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{8,15}$");
    @Override
    public void validate(SmsPayload payload) {
        if (payload == null) throw new NotificationValidationException("SmsPayload es null");
        if (payload.getPhoneNumber() == null || !PHONE.matcher(payload.getPhoneNumber()).matches())
            throw new NotificationValidationException("Teléfono inválido");
        if (payload.getMessage() == null || payload.getMessage().isBlank())
            throw new NotificationValidationException("Message es obligatorio para SMS");
    }
}
