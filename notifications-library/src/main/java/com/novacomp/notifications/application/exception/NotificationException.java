package com.novacomp.notifications.application.exception;

public class NotificationException extends RuntimeException{
    public NotificationException(String message) { super(message); }
    public NotificationException(String message, Throwable cause) { super(message, cause); }
}
