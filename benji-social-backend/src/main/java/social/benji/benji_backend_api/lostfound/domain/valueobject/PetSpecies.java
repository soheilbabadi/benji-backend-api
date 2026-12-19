package social.benji.benji_backend_api.lostfound.domain.valueobject;

import lombok.Getter;

import java.util.Locale;

@Getter
public enum PetSpecies {
    DOG("سگ"),
    CAT("گربه");

    private final String value;

    PetSpecies(String value) {
        this.value = value;
    }

    public static PetSpecies fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PetSpecies item : PetSpecies.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }

    public static PetSpecies from(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Species is required");
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Species must be DOG or CAT");
        }
    }
}
