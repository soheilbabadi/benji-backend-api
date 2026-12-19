package social.benji.benji_backend_api.reminder.domain.valueobject;

import lombok.Getter;

@Getter
public enum IntervalUnit {
    DAYS("روز"),
    WEEKS("هفته"),
    MONTHS("ماه"),
    YEARS("سال");

    private final String value;

    IntervalUnit(String value) {
        this.value = value;
    }

    public static IntervalUnit fromString(String input) {
        if (input == null) {
            return null;
        }

        for (IntervalUnit item : IntervalUnit.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
