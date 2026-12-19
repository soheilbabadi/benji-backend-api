package social.benji.benji_backend_api.checkin.domain.valueobject;

import lombok.Getter;

@Getter
public enum EnergyLevel {
    GOOD("خوب"),
    NORMAL("عادی"),
    LOW("کم");

    private final String value;

    EnergyLevel(String value) {
        this.value = value;
    }

    public static EnergyLevel fromString(String input) {
        if (input == null) {
            return null;
        }

        for (EnergyLevel item : EnergyLevel.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
