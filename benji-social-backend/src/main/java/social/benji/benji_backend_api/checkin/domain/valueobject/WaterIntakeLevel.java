package social.benji.benji_backend_api.checkin.domain.valueobject;

import lombok.Getter;

@Getter
public enum WaterIntakeLevel {
    NORMAL("عادی"),
    MORE_THAN_USUAL("بیشتر از معمول"),
    LESS_THAN_USUAL("کمتر از معمول");

    private final String value;

    WaterIntakeLevel(String value) {
        this.value = value;
    }

    public static WaterIntakeLevel fromString(String input) {
        if (input == null) {
            return null;
        }

        for (WaterIntakeLevel item : WaterIntakeLevel.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
