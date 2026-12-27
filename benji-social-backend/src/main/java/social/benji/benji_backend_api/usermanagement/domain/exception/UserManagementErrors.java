package social.benji.benji_backend_api.usermanagement.domain.exception;

import java.util.function.Supplier;

import org.springframework.http.HttpStatus;
import social.benji.benji_backend_api.exception.BenjiCustomException;

/**
 * Factory for the module's error vocabulary. Codes are stable machine-readable
 * identifiers exposed in API error payloads.
 */
public final class UserManagementErrors {

    private UserManagementErrors() {
    }

    public static BenjiCustomException invalidMobileNumber() {
        return new BenjiCustomException(
                "INVALID_MOBILE_NUMBER",
                "The mobile number is not valid.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException invalidEmail() {
        return new BenjiCustomException(
                "INVALID_EMAIL",
                "The email address is not valid.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException otpInvalid() {
        return new BenjiCustomException(
                "OTP_INVALID",
                "The verification code is incorrect.",
                HttpStatus.UNAUTHORIZED);
    }

    public static BenjiCustomException otpExpired() {
        return new BenjiCustomException(
                "OTP_EXPIRED",
                "The verification code has expired.",
                HttpStatus.UNAUTHORIZED);
    }

    public static BenjiCustomException otpTooManyAttempts() {
        return new BenjiCustomException(
                "OTP_TOO_MANY_ATTEMPTS",
                "Too many incorrect attempts. Please request a new code.",
                HttpStatus.UNAUTHORIZED);
    }

    public static BenjiCustomException otpRateLimited() {
        return new BenjiCustomException(
                "OTP_RATE_LIMITED",
                "Please wait before requesting another code.",
                HttpStatus.TOO_MANY_REQUESTS);
    }

    /**
     * Rate-limit rejection that also carries the Retry-After hint (seconds) so
     * clients know exactly when the next OTP request will be accepted.
     */
    public static BenjiCustomException otpRateLimited(long retryAfterSeconds) {
        return new BenjiCustomException(
                "OTP_RATE_LIMITED",
                "Please wait at least " + retryAfterSeconds + " seconds before requesting another code.",
                HttpStatus.TOO_MANY_REQUESTS, retryAfterSeconds);
    }

    public static BenjiCustomException userBlocked() {
        return new BenjiCustomException(
                "USER_BLOCKED",
                "This account is not allowed to sign in.",
                HttpStatus.FORBIDDEN);
    }

    public static BenjiCustomException authenticationFailed() {
        return new BenjiCustomException(
                "AUTHENTICATION_FAILED",
                "Authentication failed.",
                HttpStatus.UNAUTHORIZED);
    }

    public static BenjiCustomException invalidRefreshToken() {
        return new BenjiCustomException(
                "INVALID_REFRESH_TOKEN",
                "The refresh token is invalid.",
                HttpStatus.UNAUTHORIZED);
    }

    public static BenjiCustomException emailAlreadyInUse() {
        return new BenjiCustomException(
                "EMAIL_ALREADY_IN_USE",
                "This email address is already in use.",
                HttpStatus.CONFLICT);
    }

    public static BenjiCustomException emailReadOnly() {
        return new BenjiCustomException(
                "EMAIL_READ_ONLY",
                "The email address is your login identifier and cannot be changed here.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException invalidUsername() {
        return new BenjiCustomException(
                "INVALID_USERNAME",
                "Username must be 3-30 characters using letters, digits, dots or underscores.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException nameRequired() {
        return new BenjiCustomException(
                "NAME_REQUIRED",
                "Name must not be blank.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException usernameAlreadyInUse() {
        return new BenjiCustomException(
                "USERNAME_ALREADY_IN_USE",
                "This username is already taken.",
                HttpStatus.CONFLICT);
    }

    public static BenjiCustomException invalidAvatar() {
        return new BenjiCustomException(
                "INVALID_AVATAR",
                "Avatar must be a JPEG, PNG or WebP image matching the declared content type.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException avatarTooLarge() {
        return new BenjiCustomException(
                "AVATAR_TOO_LARGE",
                "Avatar must be non-empty and at most 5 MB.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException avatarStorageUnavailable() {
        return new BenjiCustomException(
                "AVATAR_STORAGE_UNAVAILABLE",
                "The image storage service is currently unavailable.",
                HttpStatus.SERVICE_UNAVAILABLE);
    }

    public static BenjiCustomException invalidRole(String role) {
        return new BenjiCustomException(
                "INVALID_ROLE",
                "Unknown role \"" + (role == null ? "" : role)
                        + "\". Allowed roles: USER, EXPERT, ADMIN.",
                HttpStatus.BAD_REQUEST);
    }

    /** Uniform message for any missing target; never leaks whether the id exists at all. */
    public static BenjiCustomException userNotFound() {
        return new BenjiCustomException(
                "USER_NOT_FOUND",
                "No active user was found for the given identifier.",
                HttpStatus.NOT_FOUND);
    }

    public static BenjiCustomException cannotChangeOwnRole() {
        return new BenjiCustomException(
                "CANNOT_CHANGE_OWN_ROLE",
                "You cannot change your own role.",
                HttpStatus.BAD_REQUEST);
    }

    public static BenjiCustomException profileNotFound() {
        return new BenjiCustomException(
                "PROFILE_NOT_FOUND",
                "No active profile was found for the given identifier.",
                HttpStatus.NOT_FOUND);
    }

    /** Uniform failure used when no active account matches an authenticated principal. */
    public static Supplier<BenjiCustomException> accountUnavailable() {
        return () -> new BenjiCustomException(
                "AUTHENTICATION_FAILED",
                "Authentication failed.",
                HttpStatus.UNAUTHORIZED);
    }
}
