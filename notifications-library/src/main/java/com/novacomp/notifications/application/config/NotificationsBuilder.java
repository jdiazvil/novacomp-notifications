package com.novacomp.notifications.application.config;

import com.novacomp.notifications.application.ports.in.NotificationSender;
import com.novacomp.notifications.application.ports.out.EmailGateway;
import com.novacomp.notifications.application.ports.out.NotificationGateway;
import com.novacomp.notifications.application.ports.out.PushGateway;
import com.novacomp.notifications.application.ports.out.SmsGateway;
import com.novacomp.notifications.application.service.DefaultNotificationSender;
import com.novacomp.notifications.application.service.routing.ProviderRegistry;
import com.novacomp.notifications.application.validation.EmailValidator;
import com.novacomp.notifications.application.validation.NotificationValidator;
import com.novacomp.notifications.application.validation.PushValidator;
import com.novacomp.notifications.application.validation.SmsValidator;
import com.novacomp.notifications.domain.model.Channel;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;

public class NotificationsBuilder {
    private final ProviderRegistry registry = new ProviderRegistry();
    private final Map<Channel, NotificationValidator<?>> validatorsByChannel = new EnumMap<>(Channel.class);

    private volatile Executor asyncExecutor;

    public NotificationsBuilder emailProvider(String name, EmailGateway gateway, boolean asDefault) {
        registry.registerEmailProvider(Objects.requireNonNull(name), Objects.requireNonNull(gateway), asDefault);
        return this;
    }

    public NotificationsBuilder smsProvider(String name, SmsGateway gateway, boolean asDefault) {
        registry.registerSmsProvider(Objects.requireNonNull(name), Objects.requireNonNull(gateway), asDefault);
        return this;
    }

    public NotificationsBuilder pushProvider(String name, PushGateway gateway, boolean asDefault) {
        registry.registerPushProvider(Objects.requireNonNull(name), Objects.requireNonNull(gateway), asDefault);
        return this;
    }

    /**
     * Registro genérico de provider para extender a nuevos canales
     */
    public NotificationsBuilder provider(Channel channel, String name, NotificationGateway<?> gateway, boolean asDefault) {
        registry.registerProvider(
                Objects.requireNonNull(channel),
                Objects.requireNonNull(name),
                Objects.requireNonNull(gateway),
                asDefault
        );
        return this;
    }

    /**
     * Registro genérico de validator por canal
     */
    public NotificationsBuilder validator(Channel channel, NotificationValidator<?> validator) {
        validatorsByChannel.put(Objects.requireNonNull(channel), Objects.requireNonNull(validator));
        return this;
    }

    public NotificationsBuilder asyncExecutor(Executor executor) {
        this.asyncExecutor = executor; // puede ser null (significa: usa common pool)
        return this;
    }

    public Executor executor() {
        return asyncExecutor;
    }

    public NotificationSender build() {
        // Default validators para los 3 canales obligatorios
        validatorsByChannel.putIfAbsent(Channel.EMAIL, new EmailValidator());
        validatorsByChannel.putIfAbsent(Channel.SMS, new SmsValidator());
        validatorsByChannel.putIfAbsent(Channel.PUSH, new PushValidator());

        return new DefaultNotificationSender(registry, validatorsByChannel);
    }
}
