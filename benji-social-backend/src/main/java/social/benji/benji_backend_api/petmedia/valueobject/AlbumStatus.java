package social.benji.benji_backend_api.petmedia.valueobject;

import lombok.Getter;

/** Albums are hard-deleted in Benji's MVP, so only ACTIVE albums exist. */
@Getter
public enum AlbumStatus {
    ACTIVE("فعال");

    private final String value;

    AlbumStatus(String value) {
        this.value = value;
    }

    public static AlbumStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (AlbumStatus item : AlbumStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
