package com.novacomp;

import com.novacomp.notifications.application.config.Notifications;
import com.novacomp.notifications.application.result.DeliveryStatus;
import com.novacomp.notifications.domain.model.Notification;
import com.novacomp.notifications.domain.model.payload.EmailPayload;
import com.novacomp.notifications.domain.model.payload.PushPayload;
import com.novacomp.notifications.domain.model.payload.SmsPayload;
import com.novacomp.notifications.infraestructure.email.SendGridEmailAdapter;
import com.novacomp.notifications.infraestructure.push.FcmPushAdapter;
import com.novacomp.notifications.infraestructure.sms.TwilioSmsAdapter;

public class Main {
    public static void main(String[] args) {
        // 1) Configurar providers (default por canal)
        var sender = Notifications.builder()
                .emailProvider("sendgrid", new SendGridEmailAdapter("SG_API_KEY"), true)
                .smsProvider("twilio", new TwilioSmsAdapter("SID", "TOKEN"), true)
                .pushProvider("fcm", new FcmPushAdapter("FCM_SERVER_KEY"), true)
                .build();

        // 2) EMAIL
        var email = Notification.of(
                EmailPayload.builder()
                        .to("user@novacomp.com")
                        .subject("Bienvenido")
                        .body("Hola! Probando Email (simulado).")
                        .build()
        );
        printResult("EMAIL", sender.send(email));

        // 3) SMS
        var sms = Notification.of(
                SmsPayload.builder()
                        .phoneNumber("+51999999999")
                        .message("Probando SMS (simulado).")
                        .build()
        );
        printResult("SMS", sender.send(sms));

        // 4) PUSH
        var push = Notification.of(
                PushPayload.builder()
                        .deviceToken("abc123TOKENxyz")
                        .title("Alerta")
                        .body("Probando Push (simulado).")
                        .build()
        );
        printResult("PUSH", sender.send(push));
    }

    private static void printResult(String label, com.novacomp.notifications.application.result.DeliveryResult r) {
        System.out.println("\n=== " + label + " ===");
        System.out.println("Status: " + r.getStatus());

        if (r.getStatus() == DeliveryStatus.SUCCESS) {
            System.out.println("Provider: " + r.getProviderName());
            System.out.println("ProviderMessageId: " + r.getProviderMessageId());
        } else {
            System.out.println("ErrorType: " + r.getErrorType());
            System.out.println("ErrorMessage: " + r.getErrorMessage());
        }
    }
}