package social.benji.benji_backend_api.payment.domain.valueobject;

import lombok.Getter;

@Getter
public enum PaymentGatewayType {
    ZARINPAL("زرین‌پال");

    private final String value;

    PaymentGatewayType(String value) {
        this.value = value;
    }

    public static PaymentGatewayType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PaymentGatewayType item : PaymentGatewayType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
