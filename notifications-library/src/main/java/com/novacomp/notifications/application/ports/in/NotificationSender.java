package com.novacomp.notifications.application.ports.in;

import com.novacomp.notifications.application.result.DeliveryResult;
import com.novacomp.notifications.domain.model.Notification;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

public interface  NotificationSender {
    DeliveryResult send(Notification notification);

    default CompletableFuture<DeliveryResult> sendAsync(Notification notification, Executor executor) {
        return CompletableFuture.supplyAsync(() -> send(notification), executor);
    }

    default CompletableFuture<DeliveryResult> sendAsync(Notification notification) {
        return CompletableFuture.supplyAsync(() -> send(notification));
    }

    default CompletableFuture<List<DeliveryResult>> sendBatchAsync(List<Notification> notifications, Executor executor) {
        var futures = notifications.stream()
                .map(n -> sendAsync(n, executor))
                .collect(Collectors.toList());

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
    }

    default CompletableFuture<List<DeliveryResult>> sendBatchAsync(List<Notification> notifications) {
        var futures = notifications.stream()
                .map(this::sendAsync)
                .collect(Collectors.toList());

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
    }

}
