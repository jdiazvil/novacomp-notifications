package com.novacomp.notifications.application.service;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.exception.NotificationValidationException;
import com.novacomp.notifications.application.ports.in.NotificationSender;
import com.novacomp.notifications.application.ports.out.NotificationGateway;
import com.novacomp.notifications.application.result.DeliveryErrorType;
import com.novacomp.notifications.application.result.DeliveryResult;
import com.novacomp.notifications.application.result.DeliveryStatus;
import com.novacomp.notifications.application.service.routing.ProviderRegistry;
import com.novacomp.notifications.application.validation.EmailValidator;
import com.novacomp.notifications.application.validation.NotificationValidator;
import com.novacomp.notifications.application.validation.PushValidator;
import com.novacomp.notifications.application.validation.SmsValidator;
import com.novacomp.notifications.domain.model.Channel;
import com.novacomp.notifications.domain.model.Notification;
import com.novacomp.notifications.domain.model.payload.NotificationPayload;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class DefaultNotificationSender implements NotificationSender {
    private final ProviderRegistry registry;
    private final Map<Channel, NotificationValidator<?>> validatorsByChannel;

    public DefaultNotificationSender(
            ProviderRegistry registry,
            EmailValidator emailValidator,
            SmsValidator smsValidator,
            PushValidator pushValidator
    ) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.validatorsByChannel = new EnumMap<>(Channel.class);
        this.validatorsByChannel.put(Channel.EMAIL, Objects.requireNonNull(emailValidator, "emailValidator"));
        this.validatorsByChannel.put(Channel.SMS, Objects.requireNonNull(smsValidator, "smsValidator"));
        this.validatorsByChannel.put(Channel.PUSH, Objects.requireNonNull(pushValidator, "pushValidator"));
    }

    public DefaultNotificationSender(
            ProviderRegistry registry,
            Map<Channel, NotificationValidator<?>> validatorsByChannel
    ) {
        this.registry = Objects.requireNonNull(registry, "registry");
        this.validatorsByChannel = new EnumMap<>(Channel.class);
        if (validatorsByChannel != null) {
            this.validatorsByChannel.putAll(validatorsByChannel);
        }
    }

    @Override
    public DeliveryResult send(Notification notification) {
        if (notification == null || notification.getPayload() == null) {
            return DeliveryResult.builder()
                    .status(DeliveryStatus.FAILED)
                    .channel(notification != null ? notification.channel() : null)
                    .errorType(DeliveryErrorType.VALIDATION_ERROR)
                    .errorMessage("Notification o payload es null")
                    .at(Instant.now())
                    .build();
        }

        try {
            NotificationPayload payload = notification.getPayload();
            Channel channel = notification.channel();

            NotificationValidator<?> validator = validatorsByChannel.get(channel);
            if (validator == null) {
                return DeliveryResult.builder()
                        .status(DeliveryStatus.FAILED)
                        .channel(channel)
                        .errorType(DeliveryErrorType.VALIDATION_ERROR)
                        .errorMessage("No hay validator configurado para el canal: " + channel)
                        .at(Instant.now())
                        .build();
            }

            // validar (cast controlado)
            ((NotificationValidator) validator).validate(payload);

            // gateway default del canal
            NotificationGateway gw = registry.gateway(channel, null);

            String msgId = gw.send(payload);

            return DeliveryResult.builder()
                    .status(DeliveryStatus.SUCCESS)
                    .channel(channel)
                    .providerName(gw.providerName())
                    .providerMessageId(msgId)
                    .at(Instant.now())
                    .build();

        } catch (NotificationValidationException e) {
            return DeliveryResult.builder()
                    .status(DeliveryStatus.FAILED)
                    .channel(notification.channel())
                    .errorType(DeliveryErrorType.VALIDATION_ERROR)
                    .errorMessage(e.getMessage())
                    .at(Instant.now())
                    .build();
        } catch (NotificationSendException e) {
            return DeliveryResult.builder()
                    .status(DeliveryStatus.FAILED)
                    .channel(notification.channel())
                    .errorType(DeliveryErrorType.PROVIDER_ERROR)
                    .errorMessage(e.getMessage())
                    .at(Instant.now())
                    .build();
        } catch (Exception e) {
            return DeliveryResult.builder()
                    .status(DeliveryStatus.FAILED)
                    .channel(notification.channel())
                    .errorType(DeliveryErrorType.UNKNOWN)
                    .errorMessage(e.getMessage())
                    .at(Instant.now())
                    .build();
        }
    }
}
