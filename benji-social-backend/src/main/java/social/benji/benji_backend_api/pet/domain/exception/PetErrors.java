package social.benji.benji_backend_api.pet.domain.exception;

import social.benji.benji_backend_api.exception.BenjiCustomException;
import org.springframework.http.HttpStatus;

/**
 * Factory for the Pet module's error vocabulary. Ownership violations are
 * reported as PET_NOT_FOUND so callers cannot enumerate existing pet ids.
 */
public final class PetErrors {

    private PetErrors() {
    }

    public static BenjiCustomException petNotFound() {
        return new BenjiCustomException(
                "PET_NOT_FOUND",
                "Pet not found.",
                HttpStatus.NOT_FOUND, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidName() {
        return new BenjiCustomException(
                "INVALID_PET_NAME",
                "The pet name is not valid.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidBreed() {
        return new BenjiCustomException(
                "INVALID_BREED",
                "The selected breed does not match the pet species.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidDateOfBirth() {
        return new BenjiCustomException(
                "INVALID_DATE_OF_BIRTH",
                "The date of birth must not be in the future.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidWeight() {
        return new BenjiCustomException(
                "INVALID_WEIGHT",
                "The weight must be between 0 and 200 kg.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidHeight() {
        return new BenjiCustomException(
                "INVALID_HEIGHT",
                "The height must be between 0.1 and 300 cm.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidMealCount() {
        return new BenjiCustomException(
                "INVALID_MEAL_COUNT",
                "The daily meal count must be a positive number of meals.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidFoodAmount() {
        return new BenjiCustomException(
                "INVALID_FOOD_AMOUNT",
                "The daily food amount must be a positive number of grams.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidTemperamentTag(String tag) {
        return new BenjiCustomException(
                "INVALID_TEMPERAMENT_TAG",
                "The temperament tag \"" + tag + "\" is not valid (letters, digits, spaces and hyphens only).",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidAcquisitionDate() {
        return new BenjiCustomException(
                "INVALID_ACQUISITION_DATE",
                "The acquisition date must not be in the future.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidMicrochipNumber() {
        return new BenjiCustomException(
                "INVALID_MICROCHIP_NUMBER",
                "The microchip number format is not valid.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidStatusTransition() {
        return new BenjiCustomException(
                "INVALID_PET_STATUS_TRANSITION",
                "This operation is not allowed for the pet's current status.",
                HttpStatus.CONFLICT, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException lostAdvertisementDataIncomplete() {
        return new BenjiCustomException(
                "LOST_ADVERTISEMENT_DATA_INCOMPLETE",
                "The pet profile is missing information required to create a lost advertisement "
                        + "(city and a verified mobile number). Complete your profile first.",
                HttpStatus.CONFLICT, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException photoNotFound() {
        return new BenjiCustomException(
                "PET_PHOTO_NOT_FOUND",
                "Pet photo not found.",
                HttpStatus.NOT_FOUND, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException unsupportedPhotoContentType(String contentType) {
        return new BenjiCustomException(
                "UNSUPPORTED_PHOTO_CONTENT_TYPE",
                "Unsupported image type: " + contentType,
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException photoTooLarge(long maxBytes) {
        return new BenjiCustomException(
                "PHOTO_TOO_LARGE",
                "The photo exceeds the maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException photoDimensionsTooLarge(int maxDimension) {
        return new BenjiCustomException(
                "PHOTO_DIMENSIONS_TOO_LARGE",
                "The photo resolution exceeds the maximum allowed " + maxDimension + " px per side.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException emptyPhoto() {
        return new BenjiCustomException(
                "EMPTY_PHOTO",
                "The uploaded photo is empty.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException photoStorageFailure() {
        return new BenjiCustomException(
                "PET_PHOTO_STORAGE_FAILURE",
                "Pet photo storage operation failed.",
                HttpStatus.SERVICE_UNAVAILABLE, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException lifeRecordEntryNotFound() {
        return new BenjiCustomException(
                "PET_LIFE_RECORD_ENTRY_NOT_FOUND",
                "Pet life record entry not found.",
                HttpStatus.NOT_FOUND, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException lifeRecordValidation(String message) {
        return new BenjiCustomException(
                "INVALID_PET_LIFE_RECORD",
                message,
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }

    public static BenjiCustomException invalidLifeRecordWeight() {
        return new BenjiCustomException(
                "INVALID_LIFE_RECORD_WEIGHT",
                "The life record weight must be greater than 0 and less than 200 kg.",
                HttpStatus.BAD_REQUEST, 0, BenjiCustomException.ErrorFormat.PET_API);
    }
}
