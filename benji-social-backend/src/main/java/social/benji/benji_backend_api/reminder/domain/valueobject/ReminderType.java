package social.benji.benji_backend_api.reminder.domain.valueobject;

import lombok.Getter;

@Getter
public enum ReminderType {
    VACCINATION("واکسیناسیون"),
    DEWORMING("انگل‌زدایی"),
    MEDICATION("دارو"),
    GROOMING("آراستگی"),
    VET_VISIT("ویزیت دامپزشک"),
    WEIGHT_CHECK("کنترل وزن"),
    FOOD_CHANGE("تغییر غذا"),
    CUSTOM("سفارشی");

    private final String value;

    ReminderType(String value) {
        this.value = value;
    }

    public static ReminderType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ReminderType item : ReminderType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
