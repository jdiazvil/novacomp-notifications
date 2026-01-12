package com.novacomp.notifications.application;

import com.novacomp.notifications.application.exception.NotificationSendException;
import com.novacomp.notifications.application.ports.out.EmailGateway;
import com.novacomp.notifications.application.ports.out.PushGateway;
import com.novacomp.notifications.application.ports.out.SmsGateway;
import com.novacomp.notifications.application.result.DeliveryErrorType;
import com.novacomp.notifications.application.result.DeliveryStatus;
import com.novacomp.notifications.application.service.DefaultNotificationSender;
import com.novacomp.notifications.application.service.routing.ProviderRegistry;
import com.novacomp.notifications.application.validation.EmailValidator;
import com.novacomp.notifications.application.validation.PushValidator;
import com.novacomp.notifications.application.validation.SmsValidator;
import com.novacomp.notifications.domain.model.Notification;
import com.novacomp.notifications.domain.model.payload.EmailPayload;
import com.novacomp.notifications.domain.model.payload.PushPayload;
import com.novacomp.notifications.domain.model.payload.SmsPayload;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DefaultNotificationSenderTest {

    private DefaultNotificationSender newSenderWithMocks(
            EmailGateway emailGateway,
            SmsGateway smsGateway,
            PushGateway pushGateway
    ) {
        ProviderRegistry registry = new ProviderRegistry();

        // nombres reales para que coincida con asserts/expectativas
        registry.registerEmailProvider("sendgrid", emailGateway, true);
        registry.registerSmsProvider("twilio", smsGateway, true);
        registry.registerPushProvider("fcm", pushGateway, true);

        return new DefaultNotificationSender(
                registry,
                new EmailValidator(),
                new SmsValidator(),
                new PushValidator()
        );
    }

    @Test
    void should_send_email_success() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(emailGateway.providerName()).thenReturn("sendgrid");
        when(emailGateway.send(any())).thenReturn("sg-123");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        Notification n = Notification.of(
                EmailPayload.builder()
                        .to("test@novacomp.com")
                        .subject("Hello")
                        .body("Body")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.SUCCESS, result.getStatus());
        assertEquals("sendgrid", result.getProviderName());
        assertEquals("sg-123", result.getProviderMessageId());
        assertNull(result.getErrorType());
        assertNull(result.getErrorMessage());

        verify(emailGateway, times(1)).send(any(EmailPayload.class));
        verifyNoInteractions(smsGateway, pushGateway);
    }

    @Test
    void should_fail_validation_for_invalid_email() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(emailGateway.providerName()).thenReturn("sendgrid");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        Notification n = Notification.of(
                EmailPayload.builder()
                        .to("invalid-email")
                        .subject("Hello")
                        .body("Body")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.FAILED, result.getStatus());
        assertEquals(DeliveryErrorType.VALIDATION_ERROR, result.getErrorType());
        assertNotNull(result.getErrorMessage());

        // si la validación falla, no debe tocar provider
        verify(emailGateway, never()).send(any());
        verify(emailGateway, never()).providerName();
        verifyNoInteractions(smsGateway, pushGateway);
    }

    @Test
    void should_fail_provider_error_when_gateway_throws() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(emailGateway.providerName()).thenReturn("sendgrid");
        when(emailGateway.send(any())).thenThrow(new NotificationSendException("Provider down"));

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        Notification n = Notification.of(
                EmailPayload.builder()
                        .to("test@novacomp.com")
                        .subject("Hello")
                        .body("Body")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.FAILED, result.getStatus());
        assertEquals(DeliveryErrorType.PROVIDER_ERROR, result.getErrorType());
        assertTrue(result.getErrorMessage().contains("Provider down"));

        verify(emailGateway, times(1)).send(any());
        verifyNoInteractions(smsGateway, pushGateway);
    }

    @Test
    void should_send_sms_success() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(smsGateway.providerName()).thenReturn("twilio");
        when(smsGateway.send(any())).thenReturn("tw-999");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        Notification n = Notification.of(
                SmsPayload.builder()
                        .phoneNumber("+51999999999")
                        .message("Hola")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.SUCCESS, result.getStatus());
        assertEquals("twilio", result.getProviderName());
        assertEquals("tw-999", result.getProviderMessageId());

        verify(smsGateway, times(1)).send(any(SmsPayload.class));
        verifyNoInteractions(emailGateway, pushGateway);
    }

    @Test
    void should_send_push_success() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(pushGateway.providerName()).thenReturn("fcm");
        when(pushGateway.send(any())).thenReturn("fcm-777");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        Notification n = Notification.of(
                PushPayload.builder()
                        .deviceToken("abc123TOKENxyz")
                        .title("Title")
                        .body("Body")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.SUCCESS, result.getStatus());
        assertEquals("fcm", result.getProviderName());
        assertEquals("fcm-777", result.getProviderMessageId());

        verify(pushGateway, times(1)).send(any(PushPayload.class));
        verifyNoInteractions(emailGateway, smsGateway);
    }

    @Test
    void should_send_async_success() throws Exception {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(emailGateway.providerName()).thenReturn("sendgrid");
        when(emailGateway.send(any())).thenReturn("sg-async-1");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        var n = Notification.of(
                EmailPayload.builder()
                        .to("test@novacomp.com")
                        .subject("Async")
                        .body("Body")
                        .build()
        );

        var executor = Executors.newFixedThreadPool(2);
        var future = sender.sendAsync(n, executor);

        var result = future.get();

        assertEquals(DeliveryStatus.SUCCESS, result.getStatus());
        assertEquals("sg-async-1", result.getProviderMessageId());

        executor.shutdown();
    }

    @Test
    void should_send_batch_async() throws Exception {
        EmailGateway emailGateway = mock(EmailGateway.class);
        SmsGateway smsGateway = mock(SmsGateway.class);
        PushGateway pushGateway = mock(PushGateway.class);

        when(emailGateway.providerName()).thenReturn("sendgrid");
        when(emailGateway.send(any())).thenReturn("sg-1", "sg-2", "sg-3");

        DefaultNotificationSender sender = newSenderWithMocks(emailGateway, smsGateway, pushGateway);

        var batch = List.of(
                Notification.of(EmailPayload.builder().to("a@b.com").subject("S1").body("B1").build()),
                Notification.of(EmailPayload.builder().to("c@d.com").subject("S2").body("B2").build()),
                Notification.of(EmailPayload.builder().to("e@f.com").subject("S3").body("B3").build())
        );

        var executor = Executors.newFixedThreadPool(3);
        var results = sender.sendBatchAsync(batch, executor).get();

        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(r -> r.getStatus() == DeliveryStatus.SUCCESS));

        executor.shutdown();
    }

    @Test
    void should_fail_when_no_validator_configured_for_channel() {
        EmailGateway emailGateway = mock(EmailGateway.class);
        when(emailGateway.providerName()).thenReturn("sendgrid");

        ProviderRegistry registry = new ProviderRegistry();
        registry.registerEmailProvider("sendgrid", emailGateway, true);

        DefaultNotificationSender sender = new DefaultNotificationSender(registry, Map.of());

        Notification n = Notification.of(
                EmailPayload.builder()
                        .to("test@novacomp.com")
                        .subject("Hello")
                        .body("Body")
                        .build()
        );

        var result = sender.send(n);

        assertEquals(DeliveryStatus.FAILED, result.getStatus());
        assertEquals(DeliveryErrorType.VALIDATION_ERROR, result.getErrorType());
        assertTrue(result.getErrorMessage().contains("validator"));

        verify(emailGateway, never()).send(any());
    }
}
