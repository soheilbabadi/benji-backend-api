package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/** Activity-level bucket. UNKNOWN keeps the field honestly optional. */
@Getter
public enum ActivityLevel {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد"),
    UNKNOWN("نامشخص");

    private final String value;

    ActivityLevel(String value) {
        this.value = value;
    }

    public static ActivityLevel fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ActivityLevel item : ActivityLevel.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
