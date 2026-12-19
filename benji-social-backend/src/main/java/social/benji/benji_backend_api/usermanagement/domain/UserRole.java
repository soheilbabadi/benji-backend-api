package social.benji.benji_backend_api.usermanagement.domain;

import lombok.Getter;

/**
 * Single-role model for MVP. Future Expert/Admin modules reuse this column
 * rather than introducing separate identity tables.
 */
@Getter
public enum UserRole {
    USER("کاربر"),
    EXPERT("کارشناس"),
    ADMIN("مدیر");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public static UserRole fromString(String input) {
        if (input == null) {
            return null;
        }

        for (UserRole item : UserRole.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
