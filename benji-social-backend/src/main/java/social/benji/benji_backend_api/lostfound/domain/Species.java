package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** MVP supports dogs and cats only. Mirrors the lost_found_species DB enum. */
@Getter
public enum Species {
    DOG("سگ"),
    CAT("گربه");

    private final String value;

    Species(String value) {
        this.value = value;
    }

    public static Species fromString(String input) {
        if (input == null) {
            return null;
        }

        for (Species item : Species.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
