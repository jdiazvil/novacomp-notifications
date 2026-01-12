package com.novacomp.notifications.infraestructure.push;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.PushGateway;
import com.novacomp.notifications.domain.model.payload.PushPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FcmPushAdapter implements PushGateway {
    private static final Logger log = LoggerFactory.getLogger(FcmPushAdapter.class);

    private final String serverKey; // simulado
    private final ProviderFailureSimulator failureSimulator;

    public FcmPushAdapter(String serverKey) {
        this(serverKey, new ProviderFailureSimulator(0.0));
    }

    public FcmPushAdapter(String serverKey, ProviderFailureSimulator failureSimulator) {
        this.serverKey = serverKey;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "fcm";
    }

    @Override
    public String send(PushPayload payload) throws NotificationSendException {
        try {
            SimulatedLatency.sleepMillis(70);
            failureSimulator.maybeFail(providerName());

            log.info("[PUSH:{}] Token={} Title={} BodyLength={} (key=****)",
                    providerName(),
                    safeToken(payload.getDeviceToken()),
                    payload.getTitle(),
                    payload.getBody() != null ? payload.getBody().length() : 0
            );

            return ProviderIdGenerator.generate("fcm");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando PUSH con FCM (simulado): " + e.getMessage(), e);
        }
    }

    private String safeToken(String token) {
        if (token == null) return "null";
        if (token.length() <= 6) return "******";
        return token.substring(0, 3) + "..." + token.substring(token.length() - 3);
    }
}
