package social.benji.benji_backend_api.payment.domain.valueobject;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    PENDING("در انتظار"),
    SUCCESS("موفق"),
    FAILED("ناموفق"),
    CANCELLED("لغو شده"),
    VERIFYING("در حال تایید"),
    UNKNOWN("نامشخص"),
    REFUNDED("بازپرداخت شده");

    private final String value;

    PaymentStatus(String value) {
        this.value = value;
    }

    public static PaymentStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PaymentStatus item : PaymentStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
