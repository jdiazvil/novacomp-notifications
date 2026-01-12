package com.novacomp.notifications.application.validation;

import com.novacomp.notifications.application.exception.NotificationValidationException;
import com.novacomp.notifications.domain.model.payload.EmailPayload;

import java.util.regex.Pattern;

public class EmailValidator implements NotificationValidator<EmailPayload>{
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    @Override
    public void validate(EmailPayload payload) {
        if (payload == null) throw new NotificationValidationException("EmailPayload es null");
        if (payload.getTo() == null || !EMAIL.matcher(payload.getTo()).matches())
            throw new NotificationValidationException("Email destinatario inválido");
        if (payload.getSubject() == null || payload.getSubject().isBlank())
            throw new NotificationValidationException("Subject es obligatorio para Email");
        if (payload.getBody() == null || payload.getBody().isBlank())
            throw new NotificationValidationException("Body es obligatorio para Email");
    }

}
