package social.benji.benji_backend_api.pet.valueobject;

import lombok.Getter;

/**
 * Pet lifecycle. Physical deletion is intentionally not supported so future
 * Pet Life Record data can never be orphaned by a casual delete.
 *
 * <p>LOST and FOUND are profile-state markers, but marking a pet LOST also
 * automatically creates its Lost &amp; Found advertisement (see
 * {@code PetLostProfileService}); the advertisement module owns its own
 * independent state machine ({@code AdvertisementStatus}) and these statuses
 * must never be conflated with ad publication/resolution. FOUND does not
 * create or modify any advertisement.</p>
 */
@Getter
public enum PetStatus {
    ACTIVE("فعال"),
    LOST("گم شده"),
    FOUND("پیدا شده"),
    REHOMED("واگذار شده"),
    ARCHIVED("بایگانی شده"),
    DECEASED("فوت شده");

    private final String value;

    PetStatus(String value) {
        this.value = value;
    }

    public static PetStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (PetStatus item : PetStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }

    public boolean isTerminal() {
        return this == DECEASED || this == REHOMED;
    }

    /** Statuses whose profile fields stay editable (owners may complete them later). */
    public boolean isEditable() {
        return !isTerminal();
    }
}
