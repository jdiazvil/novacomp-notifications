package com.novacomp.notifications.infraestructure.email;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.EmailGateway;
import com.novacomp.notifications.domain.model.payload.EmailPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SendGridEmailAdapter implements EmailGateway {
    private static final Logger log = LoggerFactory.getLogger(SendGridEmailAdapter.class);

    private final String apiKey; // simulado (se recibe por Java, no properties)
    private final ProviderFailureSimulator failureSimulator;

    public SendGridEmailAdapter(String apiKey) {
        this(apiKey, new ProviderFailureSimulator(0.0));
    }

    public SendGridEmailAdapter(String apiKey, ProviderFailureSimulator failureSimulator) {
        this.apiKey = apiKey;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "sendgrid";
    }

    @Override
    public String send(EmailPayload payload) throws NotificationSendException {
        try {
            // Simular latencia de red / API
            SimulatedLatency.sleepMillis(80);

            // Simular falla aleatoria
            failureSimulator.maybeFail(providerName());

            // Simular "envío" (sin HTTP real)
            log.info("[EMAIL:{}] To={} Subject={} BodyLength={} (apiKey=****)",
                    providerName(),
                    payload.getTo(),
                    payload.getSubject(),
                    payload.getBody() != null ? payload.getBody().length() : 0
            );

            return ProviderIdGenerator.generate("sg");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando EMAIL con SendGrid (simulado): " + e.getMessage(), e);
        }
    }
}
