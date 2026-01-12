package com.novacomp.notifications.domain.exception;

public class InvalidNotificationException extends DomainException{
    public InvalidNotificationException(String message) { super(message); }
    public InvalidNotificationException(String message, Throwable cause) { super(message, cause); }
}
