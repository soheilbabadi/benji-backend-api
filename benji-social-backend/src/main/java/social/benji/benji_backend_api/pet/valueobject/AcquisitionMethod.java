package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/** How the pet came into the owner's care. Optional ownership information. */
@Getter
public enum AcquisitionMethod {
    ADOPTION("سرپرستی"),
    PURCHASE("خرید"),
    RESCUE("نجات"),
    OTHER("سایر");

    private final String value;

    AcquisitionMethod(String value) {
        this.value = value;
    }

    public static AcquisitionMethod fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AcquisitionMethod item : AcquisitionMethod.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
