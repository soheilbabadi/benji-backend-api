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
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    private String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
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
