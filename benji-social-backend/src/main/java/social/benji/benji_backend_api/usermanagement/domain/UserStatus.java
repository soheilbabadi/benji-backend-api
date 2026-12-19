package social.benji.benji_backend_api.usermanagement.domain;

import lombok.Getter;

@Getter
public enum UserStatus {
    ACTIVE("فعال"),
    BLOCKED("مسدود شده"),
    SUSPENDED("معلق شده"),
    DELETED("حذف شده");

    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public static UserStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (UserStatus item : UserStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
