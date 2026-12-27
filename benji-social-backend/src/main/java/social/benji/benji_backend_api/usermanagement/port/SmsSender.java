package social.benji.benji_backend_api.usermanagement.port;

import java.util.List;

/**
 * Outbound port for SMS delivery. The module never depends on a concrete
 * provider; implementations (Kavenegar, Twilio, logging stub) plug in here.
 */
public interface SmsSender {

    /**
     * Sends one message to one recipient. Returns only when the provider has
     * accepted the message; implementations must throw otherwise.
     *
     * @param to        normalized E.164 mobile number
     * @param message   body text containing the OTP — treat as secret material
     * @return one receipt per accepted recipient (empty when the implementation
     *         does not report ids, e.g. the dev logging stub)
     */
    List<SmsDeliveryReceipt> send(String to, String message);
}
