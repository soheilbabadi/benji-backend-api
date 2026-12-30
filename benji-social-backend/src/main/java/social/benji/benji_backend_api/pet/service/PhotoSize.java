package social.benji.benji_backend_api.pet.service;

/**
 * The three stored photo variants, selectable via the {@code size} query param
 * on the serving endpoints. The fallback applies when a variant is missing
 * (e.g. a photo uploaded before variants existed) or when the stored original
 * is not being kept.
 */
public enum PhotoSize {
    ORIGINAL,
    STANDARD,
    THUMB;

    /** Case-insensitive parse of the query param value; invalid values fall back to standard. */
    public static PhotoSize from(String value) {
        if (value == null || value.isBlank()) {
            return STANDARD;
        }
        return switch (value.trim().toLowerCase()) {
            case "original" -> ORIGINAL;
            case "thumb", "thumbnail" -> THUMB;
            default -> STANDARD;
        };
    }
}