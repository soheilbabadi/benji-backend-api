package social.benji.benji_backend_api.weight.domain.valueobject;

import lombok.Getter;

@Getter
public enum ChartPeriod {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه");

    private final String value;

    ChartPeriod(String value) {
        this.value = value;
    }

    public static ChartPeriod fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ChartPeriod item : ChartPeriod.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
