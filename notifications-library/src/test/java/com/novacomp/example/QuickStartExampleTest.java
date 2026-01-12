package com.novacomp.example;

import com.novacomp.notifications.application.config.Notifications;
import com.novacomp.notifications.application.result.DeliveryStatus;
import com.novacomp.notifications.application.validation.EmailValidator;
import com.novacomp.notifications.application.validation.SlackValidator;
import com.novacomp.notifications.domain.model.Channel;
import com.novacomp.notifications.domain.model.Notification;
import com.novacomp.notifications.domain.model.payload.EmailPayload;
import com.novacomp.notifications.domain.model.payload.SlackPayload;
import com.novacomp.notifications.infraestructure.email.SendGridEmailAdapter;
import com.novacomp.notifications.infraestructure.push.FcmPushAdapter;
import com.novacomp.notifications.infraestructure.slack.SlackWebhookAdapter;
import com.novacomp.notifications.infraestructure.sms.TwilioSmsAdapter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class QuickStartExampleTest {
    @Test
    void quickstart_sync_should_work() {
        var sender = Notifications.builder()
                .provider(Channel.EMAIL, "sendgrid", new SendGridEmailAdapter("SG_API_KEY"), true)
                .validator(Channel.EMAIL, new EmailValidator())
                .provider(Channel.SLACK, "slack-webhook", new SlackWebhookAdapter("https://hooks.slack.com/services/XXX/YYY/ZZZ"), true)
                .validator(Channel.SLACK, new SlackValidator())
                .build();

        var email = Notification.of(
                EmailPayload.builder()
                        .to("user@novacomp.com")
                        .subject("Bienvenido")
                        .body("Hola! Esta es una notificación.")
                        .build()
        );

        var slack = Notification.of(
                SlackPayload.builder()
                        .channelName("#alerts")
                        .message("Hola desde NovaComp Notifications")
                        .build()
        );

        var resultEmail = sender.send(email);
        assertEquals(DeliveryStatus.SUCCESS, resultEmail.getStatus());

        var resulSlack = sender.send(slack);
        assertEquals(DeliveryStatus.SUCCESS, resulSlack.getStatus());
    }

    @Test
    void quickstart_async_and_batch_should_work() throws Exception {
        var sender = Notifications.builder()
                .provider(Channel.EMAIL,"sendgrid", new SendGridEmailAdapter("SG_API_KEY"), true)
                .provider(Channel.SMS,"twilio", new TwilioSmsAdapter("SID", "TOKEN"), true)
                .provider(Channel.PUSH,"fcm", new FcmPushAdapter("FCM_SERVER_KEY"), true)
                .build();

        var email1 = Notification.of(EmailPayload.builder().to("a@novacomp.com").subject("S1").body("B1").build());
        var email2 = Notification.of(EmailPayload.builder().to("b@novacomp.com").subject("S2").body("B2").build());

        // Async con executor propio
        var executor = Executors.newFixedThreadPool(2);
        var r1 = sender.sendAsync(email1, executor).get(2, TimeUnit.SECONDS);
        var r2 = sender.sendAsync(email2, executor).get(2, TimeUnit.SECONDS);

        assertEquals(DeliveryStatus.SUCCESS, r1.getStatus());
        assertEquals(DeliveryStatus.SUCCESS, r2.getStatus());

        // Batch async
        var batch = List.of(email1, email2);
        var results = sender.sendBatchAsync(batch, executor).get(2, TimeUnit.SECONDS);

        assertEquals(2, results.size());
        assertEquals(DeliveryStatus.SUCCESS, results.get(0).getStatus());
        assertEquals(DeliveryStatus.SUCCESS, results.get(1).getStatus());

        executor.shutdown();
        executor.awaitTermination(2, TimeUnit.SECONDS);
    }
}
