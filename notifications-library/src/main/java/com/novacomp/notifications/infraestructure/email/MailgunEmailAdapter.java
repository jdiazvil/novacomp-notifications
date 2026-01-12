package com.novacomp.notifications.infraestructure.email;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.EmailGateway;
import com.novacomp.notifications.domain.model.payload.EmailPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MailgunEmailAdapter implements EmailGateway {
    private static final Logger log = LoggerFactory.getLogger(MailgunEmailAdapter.class);

    private final String token;
    private final ProviderFailureSimulator failureSimulator;

    public MailgunEmailAdapter(String token) {
        this(token, new ProviderFailureSimulator(0.0));
    }

    public MailgunEmailAdapter(String token, ProviderFailureSimulator failureSimulator) {
        this.token = token;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "mailgun";
    }

    @Override
    public String send(EmailPayload payload) throws NotificationSendException {
        try {
            SimulatedLatency.sleepMillis(60);
            failureSimulator.maybeFail(providerName());

            log.info("[EMAIL:{}] To={} Subject={} (token=****)",
                    providerName(),
                    payload.getTo(),
                    payload.getSubject()
            );

            return ProviderIdGenerator.generate("mg");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando EMAIL con Mailgun (simulado): " + e.getMessage(), e);
        }
    }

}
