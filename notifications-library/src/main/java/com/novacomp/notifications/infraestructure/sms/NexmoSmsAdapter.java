package com.novacomp.notifications.infraestructure.sms;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.SmsGateway;
import com.novacomp.notifications.domain.model.payload.SmsPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NexmoSmsAdapter implements SmsGateway {
    private static final Logger log = LoggerFactory.getLogger(NexmoSmsAdapter.class);

    private final String apiKey;    // simulado
    private final String apiSecret; // simulado
    private final ProviderFailureSimulator failureSimulator;

    public NexmoSmsAdapter(String apiKey, String apiSecret) {
        this(apiKey, apiSecret, new ProviderFailureSimulator(0.0));
    }

    public NexmoSmsAdapter(String apiKey, String apiSecret, ProviderFailureSimulator failureSimulator) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "nexmo";
    }

    @Override
    public String send(SmsPayload payload) throws NotificationSendException {
        try {
            // Simular latencia de API
            SimulatedLatency.sleepMillis(55);

            // Simular falla aleatoria
            failureSimulator.maybeFail(providerName());

            // Simular envío (sin HTTP real)
            log.info("[SMS:{}] To={} MsgLength={} (apiKey=****)",
                    providerName(),
                    payload.getPhoneNumber(),
                    payload.getMessage() != null ? payload.getMessage().length() : 0
            );

            return ProviderIdGenerator.generate("nx");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando SMS con Nexmo (simulado): " + e.getMessage(), e);
        }
    }
}
