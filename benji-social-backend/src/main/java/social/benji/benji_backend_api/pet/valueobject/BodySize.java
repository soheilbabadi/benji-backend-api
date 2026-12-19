package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/** Pet body-size bucket. UNKNOWN keeps the field honestly optional. */
@Getter
public enum BodySize {
    SMALL("کوچک"),
    MEDIUM("متوسط"),
    LARGE("بزرگ"),
    UNKNOWN("نامشخص");

    private final String value;

    BodySize(String value) {
        this.value = value;
    }

    public static BodySize fromString(String input) {
        if (input == null) {
            return null;
        }

        for (BodySize item : BodySize.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
