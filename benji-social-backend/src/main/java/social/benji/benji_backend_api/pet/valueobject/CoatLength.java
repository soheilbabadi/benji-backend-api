package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/** Coat length bucket. UNKNOWN keeps the field honestly optional. */
@Getter
public enum CoatLength {
    SHORT("کوتاه"),
    MEDIUM("متوسط"),
    LONG("بلند"),
    UNKNOWN("نامشخص");

    private final String value;

    CoatLength(String value) {
        this.value = value;
    }

    public static CoatLength fromString(String input) {
        if (input == null) {
            return null;
        }

        for (CoatLength item : CoatLength.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
