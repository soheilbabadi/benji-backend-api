package social.benji.benji_backend_api.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class BenjiExceptionHandler {

    private final MessageSource messageSource;

    /**
     * Resolves a localized message, falling back to the first argument (usually
     * the exception message) when no bundle defines the key. Without the
     * fallback a missing key throws inside the handler, the error is re-routed
     * to /error, and the client gets an unrelated 401 instead of the real error.
     */
    private String getMessage(String code, Object... args) {
        String fallback = args.length > 0 && args[0] != null
                ? String.valueOf(args[0])
                : "Internal server error";
        return messageSource.getMessage(code, args, fallback, LocaleContextHolder.getLocale());
    }

    /**
     * Resolves a localized message for {@code code}, falling back to
     * {@code fallback} when no message bundle defines the key. Keeps upload
     * validation errors client-readable even without a messages file.
     */
    private String getMessageOrDefault(String code, String fallback, Object... args) {
        return messageSource.getMessage(code, args, fallback, LocaleContextHolder.getLocale());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest request) {
        log.warn("[{}] {} — {}", status.value(), request.getRequestURI(), message);
        return ResponseEntity.status(status).body(new ErrorResponse(status, message, request.getRequestURI()));
    }

    /**
     * Request-body validation is handled explicitly so it cannot fall through to
     * the generic Exception handler below. This is more specific than Exception.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Map<String, List<String>> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(
                                fieldError -> fieldError.getDefaultMessage() != null
                                        ? fieldError.getDefaultMessage()
                                        : "Invalid value",
                                Collectors.toList())));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Request validation failed.");
        problem.setType(URI.create("https://benji.social/errors/validation-failed"));
        problem.setTitle("Validation Failed");
        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("errors", fieldErrors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        String localizedMessage = getMessage("exception.constraint_violation", message);
        return build(HttpStatus.valueOf(422), localizedMessage, request);
    }

    /**
     * Malformed query strings (non-numeric page, unknown enum value, wrong
     * parameter type) are client errors, not server failures.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = "'" + ex.getValue() + "' is not a valid value for parameter '" + ex.getName() + "'";
        log.warn("Bad request parameter at {} — {}", request.getRequestURI(), message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    /**
     * A multipart body that exceeds the servlet container limit is rejected
     * before any controller runs; without this handler it would surface as a
     * generic 500 instead of a client error.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        String message = getMessageOrDefault("exception.upload_too_large",
                "Uploaded file is too large.");
        log.warn("Upload rejected at {} — {}", request.getRequestURI(), message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    /** Malformed multipart bodies (missing boundary, truncated parts) are client errors. */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ErrorResponse> handleMultipartException(
            MultipartException ex, HttpServletRequest request) {
        String message = getMessageOrDefault("exception.multipart_invalid",
                "Request must be a valid multipart/form-data upload.");
        log.warn("Invalid multipart request at {} — {}", request.getRequestURI(), message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    /** A required upload field or request parameter was omitted by the client. */
    @ExceptionHandler({MissingServletRequestPartException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorResponse> handleMissingUploadPart(
            Exception ex, HttpServletRequest request) {
        String message = getMessageOrDefault("exception.upload_part_missing",
                "A required file field is missing from the request.");
        log.warn("Missing upload part at {} — {}", request.getRequestURI(), message);
        return build(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(TransactionException.class)
    public ResponseEntity<ErrorResponse> handleTransactionException(
            TransactionException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.transaction_error", ex.getMessage());
        return build(HttpStatus.INTERNAL_SERVER_ERROR, localizedMessage, request);
    }

    @ExceptionHandler(JpaSystemException.class)
    public ResponseEntity<ErrorResponse> handleJpaSystemException(
            JpaSystemException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.jpa_system_error", ex.getMessage());
        return build(HttpStatus.INTERNAL_SERVER_ERROR, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            BenjiCustomException.ValidationException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.validation_error", ex.getMessage());
        return build(HttpStatus.NOT_ACCEPTABLE, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            BenjiCustomException.ResourceNotFoundException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.resource_not_found", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            BenjiCustomException.AccessDeniedException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.access_denied", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, localizedMessage, request);
    }

    /** Thrown by service-level role checks (e.g. blog admin rules); a 403, not a 500. */
    @ExceptionHandler(BenjiCustomException.ResourceForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleResourceForbiddenException(
            BenjiCustomException.ResourceForbiddenException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.access_denied", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, localizedMessage, request);
    }

    /** Unknown routes are a 404, not a 500. */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            org.springframework.web.servlet.resource.NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Resource not found", request);
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleSpringAccessDeniedException(
            org.springframework.security.access.AccessDeniedException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.access_denied", ex.getMessage());
        return build(HttpStatus.FORBIDDEN, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ResourceUnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleResourceUnauthorizedException(
            BenjiCustomException.ResourceUnauthorizedException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.resource_unauthorized", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.FileContentException.class)
    public ResponseEntity<ErrorResponse> handleFileContentException(
            BenjiCustomException.FileContentException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.file_content_error", ex.getMessage());
        return build(HttpStatus.valueOf(422), localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ParentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleParentNotFoundException(
            BenjiCustomException.ParentNotFoundException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.parent_not_found", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ExcelException.class)
    public ResponseEntity<ErrorResponse> handleExcelException(
            BenjiCustomException.ExcelException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.excel_error", ex.getMessage());
        return build(HttpStatus.NOT_ACCEPTABLE, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.DuplicateEntityException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEntityException(
            BenjiCustomException.DuplicateEntityException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.duplicate_entity", ex.getMessage());
        return build(HttpStatus.CONFLICT, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.ApplicationServerException.class)
    public ResponseEntity<ErrorResponse> handleApplicationServerException(
            BenjiCustomException.ApplicationServerException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.application_server_error", ex.getMessage());
        return build(HttpStatus.INTERNAL_SERVER_ERROR, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.BpmsClientException.class)
    public ResponseEntity<ErrorResponse> handleBpmsClientException(
            BenjiCustomException.BpmsClientException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.bpms_client_error", ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.PricingCalculationException.class)
    public ResponseEntity<ErrorResponse> handlePricingCalculationException(
            BenjiCustomException.PricingCalculationException ex, HttpServletRequest request) {
        String localizedMessage = getMessage("exception.pricing_calculation_error", ex.getMessage());
        return build(HttpStatus.PRECONDITION_FAILED, localizedMessage, request);
    }

    @ExceptionHandler(BenjiCustomException.class)
    public ResponseEntity<?> handleCustomException(BenjiCustomException ex, HttpServletRequest request) {
        if (ex.getCode() == null || ex.getStatus() == null) {
            log.error("Unhandled custom exception at {}", request.getRequestURI(), ex);
            String localizedMessage = getMessage("error.global.internal_server_error");
            return build(HttpStatus.INTERNAL_SERVER_ERROR, localizedMessage, request);
        }

        return switch (ex.getErrorFormat()) {
            case PET_API -> {
                log.warn("Pet API failure [{}] {} — {}", ex.getCode(), request.getRequestURI(), ex.getMessage());
                yield ResponseEntity.status(ex.getStatus())
                        .body(new PetApiError(ex.getCode(), ex.getMessage(), Instant.now()));
            }
            case MEDIA_API -> ResponseEntity.status(ex.getStatus())
                    .body(Map.of("code", ex.getCode(), "message", ex.getMessage()));
            case PROBLEM_DETAIL -> handleProblemDetailException(ex);
        };
    }

    private ResponseEntity<ProblemDetail> handleProblemDetailException(BenjiCustomException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        problem.setTitle(HttpStatus.valueOf(ex.getStatus().value()).getReasonPhrase());
        problem.setProperty("code", ex.getCode());
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(ex.getStatus());
        if (ex.getRetryAfterSeconds() > 0) {
            // Standard rate-limit affordance so clients can back off precisely.
            builder.header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()));
            problem.setProperty("retryAfterSeconds", ex.getRetryAfterSeconds());
        }
        return builder.body(problem);
    }

    private record PetApiError(String code, String message, Instant timestamp) {
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        String localizedMessage = getMessage("error.global.internal_server_error");
        return build(HttpStatus.INTERNAL_SERVER_ERROR, localizedMessage, request);
    }

    @Getter
    public static class ErrorResponse {
        private final long timestamp = Instant.now().toEpochMilli();
        private final int status;
        private final String message;
        private final String path;

        public ErrorResponse(HttpStatus httpStatus, String message, String path) {
            this.status = httpStatus.value();
            this.message = message;
            this.path = path;
        }
    }
}
