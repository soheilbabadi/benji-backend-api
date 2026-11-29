package social.benji.benji_backend_api.payment.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.application.dto.PaymentResponse;
import social.benji.benji_backend_api.payment.domain.model.*;
import social.benji.benji_backend_api.payment.domain.repository.*;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentStatus;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentApplicationService implements PaymentUseCase {

    private final PaymentTransactionRepository transactionRepository;
    private final PaymentIdempotencyKeyRepository idempotencyRepository;
    private final PaymentWriteService paymentWriteService;
    private final PaymentGateway paymentGateway;
    @Value("${app.payment.gateway-request.max-attempts:3}")
    private int gatewayRequestMaxAttempts;
    @Value("${app.payment.gateway-request.initial-backoff-ms:250}")
    private long gatewayRequestInitialBackoffMs;
    @Value("${app.payment.verify.max-attempts:3}")
    private int gatewayVerifyMaxAttempts;
    @Value("${app.payment.verify.initial-backoff-ms:250}")
    private long gatewayVerifyInitialBackoffMs;
    @Value("${app.payment.verify.claim-lease-ms:120000}")
    private long verificationClaimLeaseMs;

    @Override
    public PaymentResponse createPayment(UUID userId, CreatePaymentRequest request) {
        Optional<PaymentIdempotencyKey> existing = idempotencyRepository.findById(request.idempotencyKey());
        PaymentTransaction tx;
        if (existing.isEmpty()) {
            try {
                tx = paymentWriteService.createTransaction(userId, request);
            } catch (PaymentWriteService.IdempotencyConflictException conflict) {
                existing = idempotencyRepository.findById(request.idempotencyKey());
                if (existing.isEmpty()) {
                    throw new IllegalArgumentException("Idempotency key is already in use", conflict);
                }
                tx = loadExistingIdempotentTransaction(userId, request, existing.get());
            }
        } else {
            tx = loadExistingIdempotentTransaction(userId, request, existing.get());
        }

        if (tx.getGatewayAuthority() != null && !tx.getGatewayAuthority().isBlank()) {
            return toResponse(tx);
        }
        PaymentGateway.GatewayRequestResult gatewayResult =
                requestGatewayWithRetry(tx.getId(), tx.getAmount());
        PaymentTransaction updated = paymentWriteService.persistGatewayMetadata(
                tx.getId(), gatewayResult.authority(), gatewayResult.paymentUrl());
        return toResponse(updated);
    }

    @Override
    public PaymentResponse verifyCallback(String authority) {
        Optional<PaymentTransaction> initial = transactionRepository.findByGatewayAuthority(authority);
        if (initial.isEmpty()) {
            throw new IllegalArgumentException("Unknown payment authority");
        }
        if (initial.get().getStatus() == PaymentStatus.SUCCESS) {
            return toResponse(initial.get());
        }
        if (initial.get().getStatus() == PaymentStatus.FAILED
                || initial.get().getStatus() == PaymentStatus.CANCELLED) {
            return toResponse(initial.get());
        }

        PaymentWriteService.VerificationClaim claim = paymentWriteService.claimVerification(
                initial.get().getId(),
                Instant.now().minusMillis(verificationClaimLeaseMs));
        if (!claim.successfulClaim()) {
            return toResponse(claim.transaction());
        }

        try {
            PaymentGateway.GatewayVerificationResult result = verifyGatewayWithRetry(
                    authority, claim.transaction().getAmount());
            return toResponse(paymentWriteService.persistVerification(
                    claim.transaction().getId(), claim.claimToken(), result));
        } catch (IllegalStateException e) {
            paymentWriteService.markVerificationUnknown(claim.transaction().getId(),
                    claim.claimToken(),
                    "Verification temporarily unavailable");
            throw e;
        }
    }

    private PaymentTransaction loadExistingIdempotentTransaction(UUID userId,
                                                                 CreatePaymentRequest request,
                                                                 PaymentIdempotencyKey key) {
        if (!key.getUserId().equals(userId)
                || key.getServiceType() != request.serviceType()
                || !key.getServiceReferenceId().equals(request.serviceReferenceId())) {
            throw new IllegalArgumentException("Idempotency key does not match payment parameters");
        }
        return transactionRepository.findById(key.getPaymentTransactionId())
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
    }

    private PaymentResponse toResponse(PaymentTransaction tx) {
        return new PaymentResponse(tx.getId(), tx.getStatus(), tx.getAmount(),
                tx.getCurrency(), tx.getGatewayAuthority(), tx.getGatewayRequestId());
    }

    private PaymentGateway.GatewayRequestResult requestGatewayWithRetry(UUID transactionId,
                                                                        Long amount) {
        return retryGatewayCall(
                gatewayRequestMaxAttempts,
                gatewayRequestInitialBackoffMs,
                () -> paymentGateway.requestPayment(transactionId, amount),
                "payment request");
    }

    private PaymentGateway.GatewayVerificationResult verifyGatewayWithRetry(String authority,
                                                                            Long amount) {
        return retryGatewayCall(
                gatewayVerifyMaxAttempts,
                gatewayVerifyInitialBackoffMs,
                () -> paymentGateway.verifyPayment(authority, amount),
                "payment verification");
    }

    private <T> T retryGatewayCall(int maxAttempts,
                                   long initialBackoffMs,
                                   GatewayCall<T> call,
                                   String operation) {
        IllegalStateException lastError = null;
        int attempts = Math.max(1, maxAttempts);
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                return call.run();
            } catch (IllegalStateException ex) {
                if (!isTransientGatewayFailure(ex) || attempt == attempts) {
                    throw ex;
                }
                lastError = ex;
                sleepWithBackoff(initialBackoffMs, attempt);
            }
        }
        throw lastError == null ? new IllegalStateException("Gateway " + operation + " failed") : lastError;
    }

    private boolean isTransientGatewayFailure(IllegalStateException ex) {
        return ex.getCause() instanceof RestClientException;
    }

    private void sleepWithBackoff(long initialBackoffMs, int attempt) {
        long base = Math.max(1L, initialBackoffMs);
        long backoff = Math.min(5_000L, base * (1L << Math.max(0, attempt - 1)));
        try {
            Thread.sleep(backoff);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gateway retry was interrupted", interrupted);
        }
    }

    @FunctionalInterface
    private interface GatewayCall<T> {
        T run();
    }

    public record PaymentSucceededPayload(
            UUID transactionId, UUID userId, PaidServiceType serviceType,
            UUID serviceReferenceId, Long amount, String currency,
            String gatewayReferenceId, Instant occurredAt) {
        public PaymentSucceededPayload(PaymentTransaction tx) {
            this(tx.getId(), tx.getUserId(), tx.getServiceType(),
                    tx.getServiceReferenceId(), tx.getAmount(), tx.getCurrency(),
                    tx.getGatewayReferenceId(), Instant.now());
        }
    }

    public record PaymentFailedPayload(
            UUID transactionId, PaidServiceType serviceType, UUID serviceReferenceId,
            String failureReason, Instant occurredAt) {
        public PaymentFailedPayload(PaymentTransaction tx) {
            this(tx.getId(), tx.getServiceType(), tx.getServiceReferenceId(),
                    tx.getFailureReason(), Instant.now());
        }
    }

    public record PaymentRefundedPayload(
            UUID transactionId, PaidServiceType serviceType, UUID serviceReferenceId,
            Instant occurredAt) {
        public PaymentRefundedPayload(PaymentTransaction tx) {
            this(tx.getId(), tx.getServiceType(), tx.getServiceReferenceId(), Instant.now());
        }
    }
}
