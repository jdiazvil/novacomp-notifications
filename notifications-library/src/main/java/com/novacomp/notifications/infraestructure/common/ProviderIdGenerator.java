package com.novacomp.notifications.infraestructure.common;

import java.util.UUID;

public final class ProviderIdGenerator {
    private ProviderIdGenerator() {}

    public static String generate(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }
}
