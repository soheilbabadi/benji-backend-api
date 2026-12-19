package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** LOST = paid (via Payment module), FOUND = always free in the MVP. */
@Getter
public enum AdvertisementType {
    LOST("گم شده"),
    FOUND("پیدا شده");

    private final String value;

    AdvertisementType(String value) {
        this.value = value;
    }

    public static AdvertisementType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AdvertisementType item : AdvertisementType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
