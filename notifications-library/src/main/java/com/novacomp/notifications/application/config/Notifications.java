package com.novacomp.notifications.application.config;

public final class Notifications {
    private Notifications() {}
    public static NotificationsBuilder builder() {
        return new NotificationsBuilder();
    }
}
