package social.benji.benji_backend_api.audit;

import lombok.Getter;

@Getter
public enum BenjiActorType {
    USER("کاربر"),
    ADMIN("مدیر"),
    SYSTEM("سیستم");

    private final String value;

    BenjiActorType(String value) {
        this.value = value;
    }

    public static BenjiActorType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (BenjiActorType item : BenjiActorType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
