package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** How precisely the incident location is known; coordinates are optional. */
@Getter
public enum LocationPrecision {
    COUNTRY("کشور"),
    CITY("شهر"),
    NEIGHBORHOOD("محله"),
    STREET("خیابان"),
    EXACT_POINT("موقعیت دقیق");

    private final String value;

    LocationPrecision(String value) {
        this.value = value;
    }

    public static LocationPrecision fromString(String input) {
        if (input == null) {
            return null;
        }

        for (LocationPrecision item : LocationPrecision.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
