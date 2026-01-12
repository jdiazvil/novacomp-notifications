package com.novacomp.notifications.infraestructure.slack;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.SlackGateway;
import com.novacomp.notifications.domain.model.payload.SlackPayload;
import com.novacomp.notifications.infraestructure.common.ProviderFailureSimulator;
import com.novacomp.notifications.infraestructure.common.ProviderIdGenerator;
import com.novacomp.notifications.infraestructure.common.SimulatedLatency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SlackWebhookAdapter implements SlackGateway {
    private static final Logger log = LoggerFactory.getLogger(SlackWebhookAdapter.class);

    private final String webhookUrl; // credencial simulada
    private final ProviderFailureSimulator failureSimulator;

    public SlackWebhookAdapter(String webhookUrl) {
        this(webhookUrl, new ProviderFailureSimulator(0.0));
    }

    public SlackWebhookAdapter(String webhookUrl, ProviderFailureSimulator failureSimulator) {
        this.webhookUrl = webhookUrl;
        this.failureSimulator = failureSimulator;
    }

    @Override
    public String providerName() {
        return "slack-webhook";
    }

    @Override
    public String send(SlackPayload payload) {
        try {
            // Simula latencia
            SimulatedLatency.sleepMillis(80);
            failureSimulator.maybeFail(providerName());

            log.info("[SLACK:{}] Channel={} MsgLength={} (webhook=****)",
                    providerName(),
                    payload.getChannelName(),
                    payload.getMessage() != null ? payload.getMessage().length() : 0
            );

            return ProviderIdGenerator.generate("slk");
        } catch (RuntimeException e) {
            throw new NotificationSendException("Error enviando Slack (simulado): " + e.getMessage(), e);
        }
    }
}
