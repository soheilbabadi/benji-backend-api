package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

@Getter
public enum PetLifeRecordSource {
    OWNER("صاحب"),
    SYSTEM("سیستم");

    private final String value;

    PetLifeRecordSource(String value) {
        this.value = value;
    }

    public static PetLifeRecordSource fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PetLifeRecordSource item : PetLifeRecordSource.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
