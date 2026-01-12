package com.novacomp.notifications.infraestructure.common;

import java.util.Random;

public class ProviderFailureSimulator {
    private final Random random;
    private final double failureRate;

    public ProviderFailureSimulator(double failureRate) {
        this(new Random(), failureRate);
    }

    public ProviderFailureSimulator(Random random, double failureRate) {
        this.random = random;
        this.failureRate = failureRate;
    }

    public void maybeFail(String providerName) {
        if (failureRate <= 0) return;

        double v = random.nextDouble();
        if (v < failureRate) {
            throw new RuntimeException("Simulated failure from provider: " + providerName);
        }
    }
}
