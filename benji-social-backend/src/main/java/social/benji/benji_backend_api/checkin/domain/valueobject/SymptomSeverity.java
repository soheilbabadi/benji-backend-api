package social.benji.benji_backend_api.checkin.domain.valueobject;

import lombok.Getter;

@Getter
public enum SymptomSeverity {
    MILD("خفیف"),
    MODERATE("متوسط"),
    SEVERE("شدید");

    private final String value;

    SymptomSeverity(String value) {
        this.value = value;
    }

    public static SymptomSeverity fromString(String input) {
        if (input == null) {
            return null;
        }

        for (SymptomSeverity item : SymptomSeverity.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
