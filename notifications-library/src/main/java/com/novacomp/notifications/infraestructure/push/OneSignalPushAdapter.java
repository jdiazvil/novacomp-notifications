package com.novacomp.notifications.infraestructure.push;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.PushGateway;
import com.novacomp.notifications.domain.model.payload.PushPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OneSignalPushAdapter implements PushGateway {
    private static final Logger log = LoggerFactory.getLogger(OneSignalPushAdapter.class);

    private final String appId;       // simulado
    private final String restApiKey;  // simulado
    private final ProviderFailureSimulator failureSimulator;

    public OneSignalPushAdapter(String appId, String restApiKey) {
        this(appId, restApiKey, new ProviderFailureSimulator(0.0));
    }

    public OneSignalPushAdapter(String appId, String restApiKey, ProviderFailureSimulator failureSimulator) {
        this.appId = appId;
        this.restApiKey = restApiKey;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "onesignal";
    }

    @Override
    public String send(PushPayload payload) throws NotificationSendException {
        try {
            // Simular latencia
            SimulatedLatency.sleepMillis(75);

            // Simular falla aleatoria
            failureSimulator.maybeFail(providerName());

            // Simular "envío"
            log.info("[PUSH:{}] AppId=**** Token={} Title={} BodyLength={}",
                    providerName(),
                    safeToken(payload.getDeviceToken()),
                    payload.getTitle(),
                    payload.getBody() != null ? payload.getBody().length() : 0
            );

            return ProviderIdGenerator.generate("os");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando PUSH con OneSignal (simulado): " + e.getMessage(), e);
        }
    }

    private String safeToken(String token) {
        if (token == null) return "null";
        if (token.length() <= 6) return "******";
        return token.substring(0, 3) + "..." + token.substring(token.length() - 3);
    }
}
