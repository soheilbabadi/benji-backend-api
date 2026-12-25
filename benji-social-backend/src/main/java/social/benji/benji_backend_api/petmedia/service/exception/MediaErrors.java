package social.benji.benji_backend_api.petmedia.service.exception;

import social.benji.benji_backend_api.exception.BenjiCustomException;
import org.springframework.http.HttpStatus;

/**
 * Error vocabulary for the pet-media module. Ownership violations surface as
 * NOT_FOUND so album/photo ids cannot be enumerated by other users.
 */
public final class MediaErrors {

    private MediaErrors() {
    }

    public static BenjiCustomException albumNotFound() {
        return new BenjiCustomException(
                "ALBUM_NOT_FOUND", "Album not found.", HttpStatus.NOT_FOUND, 0,
                BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException photoNotFound() {
        return new BenjiCustomException(
                "PHOTO_NOT_FOUND", "Photo not found.", HttpStatus.NOT_FOUND, 0,
                BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException coverNotInAlbum() {
        return new BenjiCustomException(
                "COVER_PHOTO_NOT_IN_ALBUM", "The cover photo must belong to the same album.", HttpStatus.BAD_REQUEST,
                0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException albumsNotSamePet() {
        return new BenjiCustomException(
                "ALBUMS_NOT_SAME_PET", "Photos can only move between albums of the same pet.", HttpStatus.BAD_REQUEST,
                0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException emptyFile() {
        return new BenjiCustomException(
                "EMPTY_FILE", "The uploaded file is empty.", HttpStatus.BAD_REQUEST, 0,
                BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException unsupportedContentType(String contentType) {
        return new BenjiCustomException(
                "UNSUPPORTED_CONTENT_TYPE", "Unsupported media type: " + contentType, HttpStatus.BAD_REQUEST,
                0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException tooLarge(long maxBytes) {
        return new BenjiCustomException(
                "FILE_TOO_LARGE",
                "The file exceeds the maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException corruptedImage() {
        return new BenjiCustomException(
                "CORRUPTED_IMAGE", "The image could not be decoded and appears to be corrupted.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }

    public static BenjiCustomException tooManyFiles(int max) {
        return new BenjiCustomException(
                "TOO_MANY_FILES", "At most " + max + " files may be uploaded in one request.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.MEDIA_API);
    }
}
