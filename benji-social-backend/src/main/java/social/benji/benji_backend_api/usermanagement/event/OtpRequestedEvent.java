package social.benji.benji_backend_api.usermanagement.event;

/**
 * Raised after an OTP challenge has been committed. The code is delivered by a
 * listener that runs outside the request transaction, so a slow SMS provider
 * never holds a database connection and a provider failure can never roll back
 * (or be rolled back by) the persisted challenge.
 *
 * <p>This carries secret material: it must never be logged, serialized, or
 * passed outside the SMS delivery path.
 *
 * @param mobileNumber normalized E.164 recipient
 * @param code         the one-time code to deliver
 */
public record OtpRequestedEvent(String mobileNumber, String code) {
}
