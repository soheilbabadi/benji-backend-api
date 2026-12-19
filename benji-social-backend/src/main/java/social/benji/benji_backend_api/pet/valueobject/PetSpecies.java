package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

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
}
