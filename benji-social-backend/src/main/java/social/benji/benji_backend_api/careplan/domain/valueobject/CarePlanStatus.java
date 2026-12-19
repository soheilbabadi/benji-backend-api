package social.benji.benji_backend_api.careplan.domain.valueobject;

import lombok.Getter;

@Getter
public enum CarePlanStatus {
    ACTIVE("فعال"),
    DEACTIVATED("غیرفعال");

    private final String value;

    CarePlanStatus(String value) {
        this.value = value;
    }

    public static CarePlanStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (CarePlanStatus item : CarePlanStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
