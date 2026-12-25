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
}
