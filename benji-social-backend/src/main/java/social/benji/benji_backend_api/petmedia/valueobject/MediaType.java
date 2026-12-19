package social.benji.benji_backend_api.petmedia.valueobject;

import lombok.Getter;

/** Only PHOTO is accepted today; VIDEO/DOCUMENT reserve the vocabulary for later. */
@Getter
public enum MediaType {
    PHOTO("عکس"),
    VIDEO("ویدئو"),
    DOCUMENT("سند");

    private final String value;

    MediaType(String value) {
        this.value = value;
    }

    public static MediaType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (MediaType item : MediaType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
