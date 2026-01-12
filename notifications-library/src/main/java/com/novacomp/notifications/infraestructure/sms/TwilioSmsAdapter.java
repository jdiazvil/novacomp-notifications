package com.novacomp.notifications.infraestructure.sms;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.SmsGateway;
import com.novacomp.notifications.domain.model.payload.SmsPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TwilioSmsAdapter implements SmsGateway {
    private static final Logger log = LoggerFactory.getLogger(TwilioSmsAdapter.class);

    private final String accountSid; // simulado
    private final String authToken;  // simulado
    private final ProviderFailureSimulator failureSimulator;

    public TwilioSmsAdapter(String accountSid, String authToken) {
        this(accountSid, authToken, new ProviderFailureSimulator(0.0));
    }

    public TwilioSmsAdapter(String accountSid, String authToken, ProviderFailureSimulator failureSimulator) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "twilio";
    }

    @Override
    public String send(SmsPayload payload) throws NotificationSendException {
        try {
            SimulatedLatency.sleepMillis(50);
            failureSimulator.maybeFail(providerName());

            log.info("[SMS:{}] To={} MsgLength={} (sid=****)",
                    providerName(),
                    payload.getPhoneNumber(),
                    payload.getMessage() != null ? payload.getMessage().length() : 0
            );

            return ProviderIdGenerator.generate("tw");

        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando SMS con Twilio (simulado): " + e.getMessage(), e);
        }
    }
}
