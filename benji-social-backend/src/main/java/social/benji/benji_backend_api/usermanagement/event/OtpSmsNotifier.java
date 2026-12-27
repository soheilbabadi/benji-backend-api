package social.benji.benji_backend_api.usermanagement.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import social.benji.benji_backend_api.usermanagement.port.SmsDeliveryReceipt;
import social.benji.benji_backend_api.usermanagement.port.SmsSender;

import java.util.List;

/**
 * Delivers the OTP SMS only after the challenge row has been committed.
 *
 * <p>Two reasons this is not done inline in {@code OtpService.requestOtp}:
 * the provider call would otherwise hold a DB transaction open for the whole
 * network round trip, and a send that succeeded followed by a failed commit
 * would deliver a code the user can never verify.
 *
 * <p>A provider failure here is logged but not rethrown: the challenge is
 * already durable, the user can request a resend, and the API keeps its
 * uniform response (so the endpoint cannot be used to probe which numbers are
 * valid or whether an SMS was actually accepted).
 */
@Component
public class OtpSmsNotifier {

    private static final Logger log = LoggerFactory.getLogger(OtpSmsNotifier.class);

    private final SmsSender smsSender;

    public OtpSmsNotifier(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOtpRequested(OtpRequestedEvent event) {
        try {
            List<SmsDeliveryReceipt> receipts = smsSender.send(
                    event.mobileNumber(), "Benji verification code: " + event.code());
            log.debug("OTP dispatched to {} (providerMessageId={})", mask(event.mobileNumber()),
                    receipts.isEmpty() ? "n/a" : receipts.get(0).messageId());
        } catch (RuntimeException ex) {
            // Never log the code; the provider message is already redacted.
            log.error("OTP delivery failed for {}: {}", mask(event.mobileNumber()), ex.getMessage(), ex);
        }
    }

    private String mask(String mobile) {
        if (mobile == null || mobile.length() < 6) {
            return "***";
        }
        return mobile.substring(0, Math.min(mobile.length(), 5)) + "****"
                + mobile.substring(mobile.length() - 2);
    }
}
