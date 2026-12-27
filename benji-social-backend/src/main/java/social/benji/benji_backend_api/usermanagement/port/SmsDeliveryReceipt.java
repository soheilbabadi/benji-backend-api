package social.benji.benji_backend_api.usermanagement.port;

/**
 * What a provider reported back for one recipient after an SMS was accepted.
 * The provider's own message id is kept so delivery can be queried later
 * (Kavenegar {@code /sms/status.json}) instead of guessing from logs.
 *
 * @param messageId  provider-assigned message identifier, may be null
 * @param statusText provider's human-readable status, may be null
 * @param cost       provider-reported cost in the smallest currency unit, may be null
 */
public record SmsDeliveryReceipt(String messageId, String statusText, Integer cost) {
}
