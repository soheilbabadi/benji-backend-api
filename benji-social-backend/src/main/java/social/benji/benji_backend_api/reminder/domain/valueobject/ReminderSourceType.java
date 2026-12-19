package social.benji.benji_backend_api.reminder.domain.valueobject;

import lombok.Getter;

@Getter
public enum ReminderSourceType {
    MANUAL("دستی"),
    CARE_PLAN("برنامه مراقبتی"),
    VACCINATION("واکسیناسیون"),
    MEDICATION("دارو");

    private final String value;

    ReminderSourceType(String value) {
        this.value = value;
    }

    public static ReminderSourceType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ReminderSourceType item : ReminderSourceType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
