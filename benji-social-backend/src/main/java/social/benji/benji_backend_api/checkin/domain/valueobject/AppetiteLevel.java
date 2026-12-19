package social.benji.benji_backend_api.checkin.domain.valueobject;

import lombok.Getter;

@Getter
public enum AppetiteLevel {
    GOOD("خوب"),
    NORMAL("عادی"),
    LOW("کم"),
    VERY_LOW("خیلی کم");

    private final String value;

    AppetiteLevel(String value) {
        this.value = value;
    }

    public static AppetiteLevel fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AppetiteLevel item : AppetiteLevel.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
