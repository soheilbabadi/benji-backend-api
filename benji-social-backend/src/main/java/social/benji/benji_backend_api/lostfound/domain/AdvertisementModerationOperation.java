package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

@Getter
public enum AdvertisementModerationOperation {
    APPROVED("تایید شده"),
    REJECTED("رد شده"),
    DEACTIVATED("غیرفعال شده"),
    DELETED("حذف شده");

    private final String value;

    AdvertisementModerationOperation(String value) {
        this.value = value;
    }

    public static AdvertisementModerationOperation fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AdvertisementModerationOperation item : AdvertisementModerationOperation.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
