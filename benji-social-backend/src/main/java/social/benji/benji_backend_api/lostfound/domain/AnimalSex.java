package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** Mirrors the lost_found_sex DB enum. UNKNOWN allowed for FOUND reports. */
@Getter
public enum AnimalSex {
    MALE("نر"),
    FEMALE("ماده"),
    UNKNOWN("نامشخص");

    private final String value;

    AnimalSex(String value) {
        this.value = value;
    }

    public static AnimalSex fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AnimalSex item : AnimalSex.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
