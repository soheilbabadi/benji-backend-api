package social.benji.benji_backend_api.payment.domain;

import lombok.Getter;

/** Supported payment gateways. Wallet will be added here later without touching the core. */
@Getter
public enum PaymentGateway {
    ZARINPAL("زرین‌پال");

    private final String value;

    PaymentGateway(String value) {
        this.value = value;
    }

    public static PaymentGateway fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PaymentGateway item : PaymentGateway.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
