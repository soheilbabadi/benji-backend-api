package social.benji.benji_backend_api.usermanagement.port.impl;

import com.kavenegar.sdk.KavenegarApi;
import com.kavenegar.sdk.excepctions.BaseException;
import com.kavenegar.sdk.models.SendResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.usermanagement.port.SmsDeliveryReceipt;
import social.benji.benji_backend_api.usermanagement.port.SmsSender;

import java.util.List;

/**
 * Production {@link SmsSender} backed by the official Kavenegar Java SDK
 * ({@code com.github.kavenegar:kavenegar-java}), which posts to
 * {@code /v1/{api-key}/sms/send.json}.
 *
 * <p>The SDK owns request encoding and the parsing of the {@code return}
 * envelope; it throws {@link com.kavenegar.sdk.excepctions.ApiException} for a
 * non-200 API status (e.g. 412 "invalid sender") and
 * {@link com.kavenegar.sdk.excepctions.HttpException} for a non-200 HTTP
 * response. It does <em>not</em> inspect the per-message status, so a 200
 * envelope that carries a failed entry is still checked here.
 *
 * <p>OTP bodies are treated as secret material: they are never logged, and the
 * token is stripped from every error message.
 */
@Component
public class KavenegarSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(KavenegarSmsSender.class);

    /**
     * Per-message status codes returned inside {@code entries[]} that mean the
     * message was not queued. 1-4 are in-flight/final-success states.
     */
    private static final int STATUS_DELIVERY_FAILED = 5;
    private static final int STATUS_CANCELLED = 6;
    private static final int STATUS_INVALID_RECEPTOR = 11;

    @Value("${benji.sms.kavenegar.api-token:}")
    private String apiToken;

    @Value("${benji.sms.kavenegar.sender:}")
    private String sender;

    private KavenegarApi api;

    @Override
    public List<SmsDeliveryReceipt> send(String to, String message) {
        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalStateException("Kavenegar API token not configured (benji.sms.kavenegar.api-token)");
        }
        if (sender == null || sender.isBlank()) {
            // The SDK always puts a "sender" field on the request, and Kavenegar
            // rejects an empty line with 412; omit the field from the panel side
            // or set benji.sms.kavenegar.sender explicitly.
            throw new IllegalStateException("Kavenegar sender line not configured (benji.sms.kavenegar.sender)");
        }

        SendResult result;
        try {
            result = api().send(sender, toReceptor(to), message);
        } catch (BaseException ex) {
            // Never log the message body: it carries the OTP.
            throw new IllegalStateException("Kavenegar rejected SMS for " + mask(to)
                    + " (" + ex.getClass().getSimpleName() + "): " + redact(ex.getMessage()), ex);
        }

        if (result == null) {
            throw new IllegalStateException("Kavenegar returned no result for " + mask(to));
        }
        if (isEntryFailure(result.getStatus())) {
            throw new IllegalStateException("Kavenegar did not queue SMS for " + mask(to)
                    + " (messageStatus=" + result.getStatus() + "): " + result.getStatusText());
        }

        log.debug("SMS accepted by Kavenegar for {} (messageId={})", mask(to), result.getMessageId());
        return List.of(new SmsDeliveryReceipt(
                String.valueOf(result.getMessageId()), result.getStatusText(), result.getCost()));
    }

    /**
     * Built on first use: {@code apiToken} is injected into the field, which
     * happens after construction, and constructing the client is trivial.
     */
    private KavenegarApi api() {
        if (api == null) {
            api = new KavenegarApi(apiToken);
        }
        return api;
    }

    private boolean isEntryFailure(int status) {
        return status == STATUS_DELIVERY_FAILED
                || status == STATUS_CANCELLED
                || status == STATUS_INVALID_RECEPTOR;
    }

    /**
     * Turns the E.164 form used internally ({@code +989121234567}) into the
     * local form Kavenegar expects ({@code 09121234567}). Other numbers are
     * passed through unchanged.
     */
    private String toReceptor(String e164) {
        if (e164 == null || e164.isBlank()) {
            throw new IllegalArgumentException("SMS recipient must not be blank");
        }
        String digits = e164.startsWith("+") ? e164.substring(1) : e164;
        if (digits.startsWith("98") && digits.length() == 12) {
            return "0" + digits.substring(2);
        }
        return digits;
    }

    /**
     * Removes the API token from any text before it can reach logs or exceptions.
     */
    private String redact(String text) {
        if (text == null) {
            return "";
        }
        if (apiToken == null || apiToken.isBlank()) {
            return text;
        }
        return text.replace(apiToken, "[REDACTED]");
    }

    private String mask(String mobile) {
        if (mobile == null || mobile.length() < 6) {
            return "***";
        }
        return mobile.substring(0, Math.min(mobile.length(), 5)) + "****"
                + mobile.substring(mobile.length() - 2);
    }
}
