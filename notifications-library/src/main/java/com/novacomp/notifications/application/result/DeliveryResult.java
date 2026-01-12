package com.novacomp.notifications.application.result;

import com.novacomp.notifications.domain.model.Channel;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder(toBuilder = true)
public class DeliveryResult {
    DeliveryStatus status;
    Channel channel;

    String providerName;
    String providerMessageId;

    DeliveryErrorType errorType;
    String errorMessage;

    Instant at;
}
