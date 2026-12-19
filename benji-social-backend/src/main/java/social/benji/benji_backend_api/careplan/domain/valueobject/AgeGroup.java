package social.benji.benji_backend_api.careplan.domain.valueobject;

import lombok.Getter;

@Getter
public enum AgeGroup {
    PUPPY("توله"),
    ADULT("بالغ"),
    SENIOR("سالمند"),
    ALL("همه");

    private final String value;

    AgeGroup(String value) {
        this.value = value;
    }

    public static AgeGroup fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AgeGroup item : AgeGroup.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
