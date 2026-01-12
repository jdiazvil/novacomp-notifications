package com.novacomp.notifications.application.validation;

import com.novacomp.notifications.application.exception.NotificationValidationException;

public interface NotificationValidator<T> {
    void validate(T payload) throws NotificationValidationException;
}
