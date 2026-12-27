package social.benji.benji_backend_api.usermanagement.port.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import social.benji.benji_backend_api.usermanagement.port.SmsDeliveryReceipt;
import social.benji.benji_backend_api.usermanagement.port.SmsSender;

import java.util.List;

/**
 * Production {@link SmsSender} that routes OTP messages through the Kavenegar
 * provider ({@link KavenegarSmsSender}) and logs the delivery outcome. Kept as
 * the {@code @Primary} bean so {@code OtpService} has a single injection point
 * for production-specific behaviour (retries, audit) while
 * {@link LoggingSmsSender} stays active in dev.
 *
 * <p>OTP bodies are treated as secret material: they are never logged here.
 */
@Component
@Primary
@Profile("!dev")
public class SmsNotificationSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    private final KavenegarSmsSender kavenegarSmsSender;

    public SmsNotificationSender(KavenegarSmsSender kavenegarSmsSender) {
        this.kavenegarSmsSender = kavenegarSmsSender;
    }

    @Override
    public List<SmsDeliveryReceipt> send(String to, String message) {
        // Delegate to the Kavenegar-backed sender; it performs the actual HTTP
        // call and throws if the provider rejects the message.
        List<SmsDeliveryReceipt> receipts = kavenegarSmsSender.send(to, message);

        log.debug("OTP sent via SMS notification service for {} (providerMessageId={})",
                mask(to), receipts.isEmpty() ? "n/a" : receipts.get(0).messageId());
        return receipts;
    }

    private String mask(String mobile) {
        if (mobile == null || mobile.length() < 6) {
            return "***";
        }
        return mobile.substring(0, Math.min(mobile.length(), 5)) + "****"
                + mobile.substring(mobile.length() - 2);
    }
}
