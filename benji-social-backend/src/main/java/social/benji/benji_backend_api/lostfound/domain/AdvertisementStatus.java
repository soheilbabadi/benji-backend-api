package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

@Getter
public enum AdvertisementStatus {
    UNDER_REVIEW("در حال بررسی"),
    REJECTED("رد شده"),
    PAYMENT_PENDING("در انتظار پرداخت"),
    PUBLISHED("منتشر شده"),
    EXPIRED("منقضی شده"),
    DEACTIVATED("غیرفعال شده");

    private final String value;

    AdvertisementStatus(String value) {
        this.value = value;
    }

    public static AdvertisementStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AdvertisementStatus item : AdvertisementStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }

    /** Compatibility projection of the independent lifecycle state. */
    public boolean isPubliclyVisible() {
        return this == PUBLISHED;
    }

    /** Compatibility projection: only rejected advertisements are owner-editable. */
    public boolean isEditable() {
        return this == REJECTED;
    }
}
