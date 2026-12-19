package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

@Getter
public enum AdvertisementDeletionStatus {
    PENDING("در انتظار"),
    PROCESSING("در حال پردازش"),
    FAILED("ناموفق");

    private final String value;

    AdvertisementDeletionStatus(String value) {
        this.value = value;
    }

    public static AdvertisementDeletionStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AdvertisementDeletionStatus item : AdvertisementDeletionStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
