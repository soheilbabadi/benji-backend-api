package social.benji.benji_backend_api.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;
import java.util.List;

@Slf4j
public class BenjiCustomException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 2937969386484720825L;

    private final String code;
    private final HttpStatus status;
    private final long retryAfterSeconds;
    private final ErrorFormat errorFormat;

    public BenjiCustomException(String code, String message, HttpStatus status) {
        this(code, message, status, 0, ErrorFormat.PROBLEM_DETAIL);
    }

    public BenjiCustomException(String code, String message, HttpStatus status, long retryAfterSeconds) {
        this(code, message, status, retryAfterSeconds, ErrorFormat.PROBLEM_DETAIL);
    }

    public BenjiCustomException(
            String code, String message, HttpStatus status, long retryAfterSeconds, ErrorFormat errorFormat) {
        super(message);
        this.code = code;
        this.status = status;
        this.retryAfterSeconds = retryAfterSeconds;
        this.errorFormat = errorFormat;
    }

    protected BenjiCustomException(String message) {
        super(message);
        this.code = null;
        this.status = null;
        this.retryAfterSeconds = 0;
        this.errorFormat = ErrorFormat.PROBLEM_DETAIL;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }

    public ErrorFormat getErrorFormat() {
        return errorFormat;
    }

    public enum ErrorFormat {
        PET_API,
        MEDIA_API,
        PROBLEM_DETAIL
    }

    private static void logException(RuntimeException exception, String message) {
        String className = exception.getClass().getSimpleName();
        log.error("{}: {}", className, message, exception);
    }

    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public static class ResourceNotFoundException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 8490379462774046464L;

        public ResourceNotFoundException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class ResourceUnauthorizedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 8490379462774046464L;

        public ResourceUnauthorizedException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public static class AccessDeniedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 8824943035015754069L;

        public AccessDeniedException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public static class ResourceForbiddenException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 8824943035015754070L;

        public ResourceForbiddenException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.CONFLICT)
    public static class DuplicateEntityException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 6097697152768645228L;

        public DuplicateEntityException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    public static class ApplicationServerException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = -1584388453062884064L;

        public ApplicationServerException(String message) {
            super(message);
            logException(this, message);
        }
    }

    public static class ExcelException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = -9214904749662505366L;

        public ExcelException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public static class ParentNotFoundException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = -5814948709735338639L;

        public ParentNotFoundException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.NOT_ACCEPTABLE)
    public static class ValidationException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = -5814948709735338639L;

        public ValidationException(String message) {
            super(message);
            logException(this, message);
        }

        public ValidationException(String message, List<String> errors) {
            super(message + ": " + String.join(", ", errors));
            logException(this, message);
        }
    }

    public static class FileContentException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 8038292358982007090L;

        public FileContentException(String message) {
            super(message);
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_GATEWAY)
    public static class BpmsClientException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = -361685711987710436L;

        public BpmsClientException(String message, List<String> errors) {
            super(message + ": " + String.join(", ", errors));
            logException(this, message);
        }
    }

    @ResponseStatus(value = HttpStatus.PRECONDITION_FAILED)
    public static class PricingCalculationException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 4798201507748740416L;

        public PricingCalculationException(String message, List<String> errors) {
            super(message + ": " + String.join(", ", errors));
            logException(this, message);
        }
    }

    // -------------------------------------------------------------------------
    // User-management / authentication error vocabulary. Codes are stable
    // machine-readable identifiers exposed in the RFC 7807 ProblemDetail
    // `code` property; messages must stay safe to expose (no enumeration
    // hints, no secrets). Each type carries its own HTTP status so the
    // generic BenjiExceptionHandler handler renders it unchanged.
    // -------------------------------------------------------------------------

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class InvalidMobileNumberException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384756L;

        public InvalidMobileNumberException() {
            super("INVALID_MOBILE_NUMBER", "The mobile number is not valid.", HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class InvalidEmailException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384757L;

        public InvalidEmailException() {
            super("INVALID_EMAIL", "The email address is not valid.", HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class OtpInvalidException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384758L;

        public OtpInvalidException() {
            super("OTP_INVALID", "The verification code is incorrect.", HttpStatus.UNAUTHORIZED);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class OtpExpiredException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384759L;

        public OtpExpiredException() {
            super("OTP_EXPIRED", "The verification code has expired.", HttpStatus.UNAUTHORIZED);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class OtpTooManyAttemptsException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384760L;

        public OtpTooManyAttemptsException() {
            super("OTP_TOO_MANY_ATTEMPTS",
                    "Too many incorrect attempts. Please request a new code.", HttpStatus.UNAUTHORIZED);
        }
    }

    @ResponseStatus(value = HttpStatus.TOO_MANY_REQUESTS)
    public static class OtpRateLimitedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 4412768091357924680L;

        public OtpRateLimitedException() {
            super("OTP_RATE_LIMITED",
                    "Please wait before requesting another code.", HttpStatus.TOO_MANY_REQUESTS);
        }

        /**
         * Rate-limit rejection that also carries the Retry-After hint (seconds) so
         * clients know exactly when the next OTP request will be accepted.
         */
        public OtpRateLimitedException(long retryAfterSeconds) {
            super("OTP_RATE_LIMITED",
                    "Please wait at least " + retryAfterSeconds + " seconds before requesting another code.",
                    HttpStatus.TOO_MANY_REQUESTS, retryAfterSeconds);
        }
    }

    /**
     * Comment-submission rate limit reached. Carries the Retry-After hint so the
     * client can back off precisely; the shared handler renders both the header
     * and the {@code retryAfterSeconds} ProblemDetail property.
     */
    @ResponseStatus(value = HttpStatus.TOO_MANY_REQUESTS)
    public static class CommentRateLimitedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 5528193047612384551L;

        public CommentRateLimitedException(long retryAfterSeconds) {
            super("COMMENT_RATE_LIMITED",
                    "Please wait at least " + retryAfterSeconds + " seconds before submitting another comment.",
                    HttpStatus.TOO_MANY_REQUESTS, retryAfterSeconds);
        }
    }

    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public static class UserBlockedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384761L;

        public UserBlockedException() {
            super("USER_BLOCKED", "This account is not allowed to sign in.", HttpStatus.FORBIDDEN);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class AuthenticationFailedException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384762L;

        public AuthenticationFailedException() {
            super("AUTHENTICATION_FAILED", "Authentication failed.", HttpStatus.UNAUTHORIZED);
        }
    }

    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public static class InvalidRefreshTokenException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384763L;

        public InvalidRefreshTokenException() {
            super("INVALID_REFRESH_TOKEN", "The refresh token is invalid.", HttpStatus.UNAUTHORIZED);
        }
    }

    @ResponseStatus(value = HttpStatus.CONFLICT)
    public static class EmailAlreadyInUseException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384764L;

        public EmailAlreadyInUseException() {
            super("EMAIL_ALREADY_IN_USE", "This email address is already in use.", HttpStatus.CONFLICT);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class EmailReadOnlyException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384765L;

        public EmailReadOnlyException() {
            super("EMAIL_READ_ONLY",
                    "The email address is your login identifier and cannot be changed here.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class InvalidUsernameException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384766L;

        public InvalidUsernameException() {
            super("INVALID_USERNAME",
                    "Username must be 3-30 characters using letters, digits, dots or underscores.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class NameRequiredException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384767L;

        public NameRequiredException() {
            super("NAME_REQUIRED", "Name must not be blank.", HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.CONFLICT)
    public static class UsernameAlreadyInUseException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384768L;

        public UsernameAlreadyInUseException() {
            super("USERNAME_ALREADY_IN_USE", "This username is already taken.", HttpStatus.CONFLICT);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class InvalidAvatarException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384769L;

        public InvalidAvatarException() {
            super("INVALID_AVATAR",
                    "Avatar must be a JPEG, PNG or WebP image matching the declared content type.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class AvatarTooLargeException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384770L;

        public AvatarTooLargeException() {
            super("AVATAR_TOO_LARGE", "Avatar must be non-empty and at most 5 MB.", HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.SERVICE_UNAVAILABLE)
    public static class AvatarStorageUnavailableException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384771L;

        public AvatarStorageUnavailableException() {
            super("AVATAR_STORAGE_UNAVAILABLE",
                    "The image storage service is currently unavailable.", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class InvalidRoleException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384772L;

        public InvalidRoleException(String role) {
            super("INVALID_ROLE",
                    "Unknown role \"" + (role == null ? "" : role)
                            + "\". Allowed roles: USER, EXPERT, ADMIN.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    /** Uniform message for any missing target; never leaks whether the id exists at all. */
    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public static class UserNotFoundException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384773L;

        public UserNotFoundException() {
            super("USER_NOT_FOUND",
                    "No active user was found for the given identifier.", HttpStatus.NOT_FOUND);
        }
    }

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    public static class CannotChangeOwnRoleException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384774L;

        public CannotChangeOwnRoleException() {
            super("CANNOT_CHANGE_OWN_ROLE", "You cannot change your own role.", HttpStatus.BAD_REQUEST);
        }
    }

    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public static class ProfileNotFoundException extends BenjiCustomException {
        @Serial
        private static final long serialVersionUID = 3189274651029384775L;

        public ProfileNotFoundException() {
            super("PROFILE_NOT_FOUND",
                    "No active profile was found for the given identifier.", HttpStatus.NOT_FOUND);
        }
    }
}
