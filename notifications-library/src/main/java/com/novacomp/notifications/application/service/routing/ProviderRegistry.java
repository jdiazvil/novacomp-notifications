package com.novacomp.notifications.application.service.routing;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.EmailGateway;
import com.novacomp.notifications.application.ports.out.NotificationGateway;
import com.novacomp.notifications.application.ports.out.PushGateway;
import com.novacomp.notifications.application.ports.out.SmsGateway;
import com.novacomp.notifications.domain.model.Channel;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProviderRegistry {
    private final Map<Channel, Map<String, NotificationGateway<?>>> providersByChannel = new EnumMap<>(Channel.class);
    private final Map<Channel, String> defaultProviderByChannel = new EnumMap<>(Channel.class);

    /**
     * Registro genérico (para nuevos canales como SLACK en el futuro).
     */
    public void registerProvider(Channel channel, String name, NotificationGateway<?> gateway, boolean makeDefault) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(gateway, "gateway");

        providersByChannel.computeIfAbsent(channel, c -> new HashMap<>()).put(name, gateway);

        // default: si se marca como default o si todavía no hay default configurado
        if (makeDefault || !defaultProviderByChannel.containsKey(channel)) {
            defaultProviderByChannel.put(channel, name);
        }
    }

    /**
     * Obtiene un gateway por canal. Si providerName es null -> usa el default del canal.
     */
    public NotificationGateway<?> gateway(Channel channel, String providerName) {
        Objects.requireNonNull(channel, "channel");

        String chosen = providerName != null ? providerName : defaultProviderByChannel.get(channel);
        if (chosen == null || chosen.isBlank()) {
            throw new NotificationSendException("No hay proveedor default configurado para el canal: " + channel);
        }

        Map<String, NotificationGateway<?>> byName = providersByChannel.get(channel);
        if (byName == null || byName.isEmpty()) {
            throw new NotificationSendException("No hay proveedores registrados para el canal: " + channel);
        }

        NotificationGateway<?> gw = byName.get(chosen);
        if (gw == null) {
            throw new NotificationSendException("Proveedor '" + chosen + "' no encontrado para el canal: " + channel);
        }
        return gw;
    }

    public void registerEmailProvider(String name, EmailGateway gateway, boolean makeDefault) {
        registerProvider(Channel.EMAIL, name, gateway, makeDefault);
    }

    public void registerSmsProvider(String name, SmsGateway gateway, boolean makeDefault) {
        registerProvider(Channel.SMS, name, gateway, makeDefault);
    }

    public void registerPushProvider(String name, PushGateway gateway, boolean makeDefault) {
        registerProvider(Channel.PUSH, name, gateway, makeDefault);
    }

    public EmailGateway email() {
        return (EmailGateway) gateway(Channel.EMAIL, null);
    }

    public SmsGateway sms() {
        return (SmsGateway) gateway(Channel.SMS, null);
    }

    public PushGateway push() {
        return (PushGateway) gateway(Channel.PUSH, null);
    }
}
