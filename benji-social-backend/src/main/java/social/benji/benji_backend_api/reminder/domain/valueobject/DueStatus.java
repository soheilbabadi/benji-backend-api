package social.benji.benji_backend_api.reminder.domain.valueobject;

import lombok.Getter;

@Getter
public enum DueStatus {
    PENDING("در انتظار"),
    NOTIFIED("اطلاع‌رسانی شده"),
    COMPLETED("انجام شده"),
    SKIPPED("رد شده");

    private final String value;

    DueStatus(String value) {
        this.value = value;
    }

    public static DueStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (DueStatus item : DueStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
