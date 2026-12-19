package social.benji.benji_backend_api.checkin.domain.valueobject;

import lombok.Getter;

@Getter
public enum SymptomType {
    VOMITING("استفراغ"),
    DIARRHEA("اسهال"),
    COUGH("سرفه"),
    ITCHING("خارش"),
    LIMPING("لنگش"),
    OTHER("سایر");

    private final String value;

    SymptomType(String value) {
        this.value = value;
    }

    public static SymptomType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (SymptomType item : SymptomType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
