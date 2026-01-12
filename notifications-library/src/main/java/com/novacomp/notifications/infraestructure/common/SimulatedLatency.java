package com.novacomp.notifications.infraestructure.common;

public final class SimulatedLatency {
    private SimulatedLatency() {}

    public static void sleepMillis(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
