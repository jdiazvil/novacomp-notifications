# NovaComp Notifications Library (Java 21)

Librería de notificaciones **agnóstica a frameworks** (sin Spring/Quarkus, sin anotaciones como `@Component/@Service`, sin YAML/properties).  
Toda la configuración se realiza mediante **código Java puro**.

> Los envíos a proveedores son **simulados** (logging + ids). No hay HTTP real.

---

## Características

- **Canales obligatorios:** Email, SMS, Push
- **Extensible (OCP):** puedes agregar nuevos canales (ej. Slack) **sin modificar** el `DefaultNotificationSender`
- **Múltiples proveedores por canal** con proveedor **default**
- **Arquitectura hexagonal:** `domain` / `application` / `infraestructure`
- **Async:** `CompletableFuture` (`sendAsync`, `sendBatchAsync`)
- **Testing:** JUnit 5 + Mockito (incluye `MainTest` requerido)

---

## Requisitos

- Java **21**
- Maven **3.9+**

---

## Instalación

### Maven

```xml
<dependency>
  <groupId>com.novacomp</groupId>
  <artifactId>notifications-library</artifactId>
  <version>1.0-SNAPSHOT</version>
</dependency>
```

## Build

```bash
mvn clean test
mvn clean package
```

---

## Quick Start

Hay un ejemplo completo de uso en:

- `src/test/java/com/novacomp/example/QuickStartExampleTest.java`

Ejecutar:

```bash
mvn -Dtest=com.novacomp.example.QuickStartExampleTest test
```

---

## Configuración

### Configurar proveedores (Java puro)

```java
import com.novacomp.notifications.application.config.Notifications;
import com.novacomp.notifications.infraestructure.email.SendGridEmailAdapter;
import com.novacomp.notifications.infraestructure.sms.TwilioSmsAdapter;
import com.novacomp.notifications.infraestructure.push.FcmPushAdapter;

var sender = Notifications.builder()
    .emailProvider("sendgrid", new SendGridEmailAdapter("SG_API_KEY"), true)
    .smsProvider("twilio", new TwilioSmsAdapter("SID", "TOKEN"), true)
    .pushProvider("fcm", new FcmPushAdapter("FCM_SERVER_KEY"), true)
    .build();
```

> También puedes usar la API genérica por canal: `provider(Channel, name, gateway, asDefault)` y registrar validadores con `validator(Channel, validator)`.

---

## Proveedores soportados (simulados)

- **Email:** SendGrid, Mailgun
- **SMS:** Twilio, Nexmo
- **Push:** FCM, OneSignal
- **Extra (demo OCP):** Slack Webhook *(si habilitaste `Channel.SLACK` y sus clases)*

---

## API Reference (principal)

### Builder

- `Notifications.builder()`
- `NotificationsBuilder.emailProvider(name, gateway, asDefault)`
- `NotificationsBuilder.smsProvider(name, gateway, asDefault)`
- `NotificationsBuilder.pushProvider(name, gateway, asDefault)`
- `NotificationsBuilder.provider(channel, name, gateway, asDefault)` *(genérico / extensible)*
- `NotificationsBuilder.validator(channel, validator)` *(genérico / extensible)*
- `build() -> NotificationSender`

### Envío

- `NotificationSender.send(Notification notification) -> DeliveryResult`
- `NotificationSender.sendAsync(Notification notification) -> CompletableFuture<DeliveryResult>`
- `NotificationSender.sendAsync(Notification notification, Executor executor) -> CompletableFuture<DeliveryResult>`
- `NotificationSender.sendBatchAsync(List<Notification> notifications) -> CompletableFuture<List<DeliveryResult>>`
- `NotificationSender.sendBatchAsync(List<Notification> notifications, Executor executor) -> CompletableFuture<List<DeliveryResult>>`

### Modelos principales

- `Notification` + `NotificationPayload` (EmailPayload / SmsPayload / PushPayload / SlackPayload)
- `DeliveryResult`:
    - `status`: `SUCCESS` / `FAILED`
    - `channel`
    - `providerName`
    - `providerMessageId`
    - `errorType` (cuando falla)
    - `errorMessage` (cuando falla)

---

## Seguridad (buenas prácticas para credenciales)

- **No hardcodear** credenciales reales en código.
- Usar **variables de entorno**, Vault, Secret Manager o un proveedor seguro.
- **No loguear secretos** (API keys, tokens, webhook URLs).
- Rotar credenciales periódicamente y aplicar principio de **menor privilegio**.
- En CI/CD, usar secretos del pipeline (GitHub Actions Secrets, GitLab CI variables, etc.).

---

## Notas de diseño

- **Ports & Adapters:** los adapters de `infraestructure` implementan gateways definidos en `application`.
- Se priorizó **extensibilidad**: registrar nuevos canales por `Channel` + `NotificationValidator` + gateway.
- Los providers son **simulados** para enfocarse en diseño (sin integraciones HTTP reales).

---

## Nota sobre IA

Se utilizó asistencia de IA (ChatGPT) para proponer arquitectura, borradores de código y documentación; las decisiones finales y ajustes fueron revisados manualmente.
