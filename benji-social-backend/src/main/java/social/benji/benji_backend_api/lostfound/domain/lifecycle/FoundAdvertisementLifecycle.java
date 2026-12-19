package social.benji.benji_backend_api.lostfound.domain.lifecycle;

import lombok.Getter;

import java.util.Set;

@Getter
public enum FoundAdvertisementLifecycle {
    UNDER_REVIEW("در حال بررسی"),
    REJECTED("رد شده"),
    PUBLISHED("منتشر شده"),
    EXPIRED("منقضی شده"),
    DEACTIVATED("غیرفعال شده");

    private final String value;

    FoundAdvertisementLifecycle(String value) {
        this.value = value;
    }

    public static FoundAdvertisementLifecycle fromString(String input) {
        if (input == null) {
            return null;
        }

        for (FoundAdvertisementLifecycle item : FoundAdvertisementLifecycle.values()) {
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

    public boolean canTransitionTo(FoundAdvertisementLifecycle next) {
        if (next == null || next == this) {
            return false;
        }
        return switch (this) {
            case UNDER_REVIEW -> Set.of(REJECTED, PUBLISHED).contains(next);
            case REJECTED -> next == UNDER_REVIEW;
            case PUBLISHED -> Set.of(EXPIRED, DEACTIVATED).contains(next);
            case EXPIRED, DEACTIVATED -> false;
        };
    }
}
