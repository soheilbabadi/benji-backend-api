package social.benji.benji_backend_api.payment.domain;

import lombok.Getter;

/** Outbox event types (mirrors the payment_event_type DB enum from changeset 004). */
@Getter
public enum PaymentEventType {
    PAYMENT_SUCCEEDED("پرداخت موفق"),
    PAYMENT_FAILED("پرداخت ناموفق"),
    PAYMENT_REFUNDED("پرداخت بازپرداخت شده");

    private final String value;

    PaymentEventType(String value) {
        this.value = value;
    }

    public static PaymentEventType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PaymentEventType item : PaymentEventType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
