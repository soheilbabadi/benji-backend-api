package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

@Getter
public enum PetSex {
    MALE("نر"),
    FEMALE("ماده"),
    UNKNOWN("نامشخص");

    private final String value;

    PetSex(String value) {
        this.value = value;
    }

    public static PetSex fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PetSex item : PetSex.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
