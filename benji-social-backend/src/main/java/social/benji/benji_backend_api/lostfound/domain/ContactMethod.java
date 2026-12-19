package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** PHONE: masked number revealed on explicit interaction. IN_APP: contact via authenticated flow. */
@Getter
public enum ContactMethod {
    PHONE("تماس تلفنی"),
    IN_APP("تماس درون‌برنامه‌ای");

    private final String value;

    ContactMethod(String value) {
        this.value = value;
    }

    public static ContactMethod fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ContactMethod item : ContactMethod.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
