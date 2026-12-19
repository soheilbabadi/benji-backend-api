package social.benji.benji_backend_api.payment.domain.valueobject;

import lombok.Getter;

@Getter
public enum PaidServiceType {
    LOST_PET_ADVERTISEMENT("آگهی گم شدن حیوان خانگی"),
    EXPERT_CONSULTATION("مشاوره تخصصی");

    private final String value;

    PaidServiceType(String value) {
        this.value = value;
    }

    public static PaidServiceType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PaidServiceType item : PaidServiceType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
