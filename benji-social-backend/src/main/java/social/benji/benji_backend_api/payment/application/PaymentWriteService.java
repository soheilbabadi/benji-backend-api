package social.benji.benji_backend_api.payment.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.domain.model.PaymentEventOutbox;
import social.benji.benji_backend_api.payment.domain.model.PaymentIdempotencyKey;
import social.benji.benji_backend_api.payment.domain.model.PaymentTransaction;
import social.benji.benji_backend_api.payment.domain.model.Tariff;
import social.benji.benji_backend_api.payment.domain.repository.PaymentEventOutboxRepository;
import social.benji.benji_backend_api.payment.domain.repository.PaymentIdempotencyKeyRepository;
import social.benji.benji_backend_api.payment.domain.repository.PaymentTransactionRepository;
import social.benji.benji_backend_api.payment.domain.repository.TariffRepository;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentEventType;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentStatus;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class PaymentWriteService {
    private static final String VERIFYING_CLAIM_PREFIX = "VERIFYING_CLAIM:";
    private static final String VERIFYING_CLAIM_LIKE_PATTERN = VERIFYING_CLAIM_PREFIX + "%";

    private final TariffRepository tariffRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PaymentIdempotencyKeyRepository idempotencyRepository;
    private final PaymentEventOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public PaymentTransaction createTransaction(UUID userId, CreatePaymentRequest request) {
        Tariff tariff = tariffRepository.findByServiceTypeAndActiveTrue(request.serviceType())
                .orElseThrow(() -> new IllegalArgumentException("No active tariff for service"));

        PaymentTransaction saved = transactionRepository.saveAndFlush(
                new PaymentTransaction(userId, request.serviceType(), request.serviceReferenceId(), tariff));
        PaymentIdempotencyKey key = new PaymentIdempotencyKey(request.idempotencyKey(),
                userId, request.serviceType(), request.serviceReferenceId(), saved.getId());
        try {
            idempotencyRepository.saveAndFlush(key);
        } catch (DataIntegrityViolationException e) {
            throw new IdempotencyConflictException(e);
        }
        return saved;
    }

    @Transactional
    public PaymentTransaction persistGatewayMetadata(UUID transactionId, String authority, String gatewayRequestId) {
        PaymentTransaction tx = transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        if (tx.getGatewayAuthority() != null && !tx.getGatewayAuthority().equals(authority)) {
            throw new IllegalStateException("Payment authority mismatch for existing transaction");
        }
        if (tx.getGatewayAuthority() == null) {
            tx.setGatewayAuthority(authority);
        }
        if (tx.getGatewayRequestId() == null) {
            tx.setGatewayRequestId(gatewayRequestId);
        }
        return transactionRepository.saveAndFlush(tx);
    }

    @Transactional
    public VerificationClaim claimVerification(UUID transactionId, Instant staleBefore) {
        String claimToken = VERIFYING_CLAIM_PREFIX + UUID.randomUUID();
        int claimedRows = transactionRepository.claimForVerification(
                transactionId,
                claimToken,
                VERIFYING_CLAIM_LIKE_PATTERN,
                staleBefore,
                Instant.now());
        PaymentTransaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        return new VerificationClaim(claimedRows == 1, tx, claimToken);
    }

    @Transactional
    public PaymentTransaction persistVerification(UUID transactionId,
                                                  String claimToken,
                                                  PaymentGateway.GatewayVerificationResult result) {
        PaymentTransaction tx = transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        if (tx.getStatus() == PaymentStatus.SUCCESS
                || tx.getStatus() == PaymentStatus.FAILED
                || tx.getStatus() == PaymentStatus.CANCELLED) {
            return tx;
        }
        if (tx.getStatus() != PaymentStatus.PENDING) {
            return tx;
        }
        if (!claimToken.equals(tx.getFailureReason())) {
            return tx;
        }

        if (result.successful()) {
            tx.markSuccess(result.referenceId());
            tx = transactionRepository.saveAndFlush(tx);
            createOutbox(tx, PaymentEventType.PAYMENT_SUCCEEDED);
        } else {
            tx.markFailed(result.failureReason());
            tx = transactionRepository.saveAndFlush(tx);
            createOutbox(tx, PaymentEventType.PAYMENT_FAILED);
        }
        return tx;
    }

    @Transactional
    public void markVerificationUnknown(UUID transactionId, String claimToken, String error) {
        PaymentTransaction tx = transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        if (tx.getStatus() == PaymentStatus.PENDING && claimToken.equals(tx.getFailureReason())) {
            tx.markVerificationTemporarilyUnavailable(error);
            transactionRepository.saveAndFlush(tx);
        }
    }

    private void createOutbox(PaymentTransaction tx, PaymentEventType eventType) {
        try {
            Object payload = switch (eventType) {
                case PAYMENT_SUCCEEDED -> new PaymentApplicationService.PaymentSucceededPayload(tx);
                case PAYMENT_FAILED -> new PaymentApplicationService.PaymentFailedPayload(tx);
                case PAYMENT_REFUNDED -> new PaymentApplicationService.PaymentRefundedPayload(tx);
            };
            String json = objectMapper.writeValueAsString(payload);
            outboxRepository.saveAndFlush(new PaymentEventOutbox(eventType, tx.getId(), json));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize payment event", e);
        }
    }

    public record VerificationClaim(boolean successfulClaim,
                                    PaymentTransaction transaction,
                                    String claimToken) {
    }

    static class IdempotencyConflictException extends RuntimeException {
        IdempotencyConflictException(Throwable cause) {
            super(cause);
        }
    }
}
