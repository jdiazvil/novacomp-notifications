package com.novacomp.notifications.domain.model.metadata;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;

import java.util.Map;

@Value
@Builder(toBuilder = true)
public class NotificationMetadata {
    String correlationId;
    @Singular("attribute")
    Map<String, String> attributes;
}
