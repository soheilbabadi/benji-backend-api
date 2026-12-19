package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/** How the pet is primarily fed. Purely optional nutrition-profile attribute. */
@Getter
public enum FoodType {
    DRY("غذای خشک"),
    WET("غذای مرطوب"),
    HOMEMADE("غذای خانگی"),
    MIXED("ترکیبی");

    private final String value;

    FoodType(String value) {
        this.value = value;
    }

    public static FoodType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (FoodType item : FoodType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
