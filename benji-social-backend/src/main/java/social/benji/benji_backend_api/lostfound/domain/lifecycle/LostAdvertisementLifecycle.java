package social.benji.benji_backend_api.lostfound.domain.lifecycle;

import lombok.Getter;

import java.util.Set;

@Getter
public enum LostAdvertisementLifecycle {
    UNDER_REVIEW("در حال بررسی"),
    REJECTED("رد شده"),
    PAYMENT_PENDING("در انتظار پرداخت"),
    PUBLISHED("منتشر شده"),
    EXPIRED("منقضی شده"),
    DEACTIVATED("غیرفعال شده");

    private final String value;

    LostAdvertisementLifecycle(String value) {
        this.value = value;
    }

    public static LostAdvertisementLifecycle fromString(String input) {
        if (input == null) {
            return null;
        }

        for (LostAdvertisementLifecycle item : LostAdvertisementLifecycle.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }

    public boolean isPubliclyVisible() {
        return this == PUBLISHED;
    }

    public boolean isOwnerEditable() {
        return this == REJECTED;
    }

    public boolean canTransitionTo(LostAdvertisementLifecycle next) {
        if (next == null || next == this) {
            return false;
        }
        return switch (this) {
            case UNDER_REVIEW -> Set.of(REJECTED, PAYMENT_PENDING).contains(next);
            case REJECTED -> next == UNDER_REVIEW;
            case PAYMENT_PENDING -> next == PUBLISHED;
            case PUBLISHED -> Set.of(EXPIRED, DEACTIVATED).contains(next);
            case EXPIRED, DEACTIVATED -> false;
        };
    }
}
