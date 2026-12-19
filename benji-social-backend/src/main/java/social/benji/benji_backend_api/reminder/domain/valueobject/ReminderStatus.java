package social.benji.benji_backend_api.reminder.domain.valueobject;

import lombok.Getter;

@Getter
public enum ReminderStatus {
    ACTIVE("فعال"),
    PAUSED("متوقف شده"),
    COMPLETED("انجام شده"),
    CANCELLED("لغو شده");

    private final String value;

    ReminderStatus(String value) {
        this.value = value;
    }

    public static ReminderStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ReminderStatus item : ReminderStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
