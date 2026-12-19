package social.benji.benji_backend_api.payment.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.domain.PaymentEventOutboxEntity;
import social.benji.benji_backend_api.payment.domain.PaymentEventType;
import social.benji.benji_backend_api.payment.domain.PaymentIdempotencyKeyEntity;
import social.benji.benji_backend_api.payment.domain.PaymentStatus;
import social.benji.benji_backend_api.payment.domain.PaymentTransactionEntity;
import social.benji.benji_backend_api.payment.domain.ServiceType;
import social.benji.benji_backend_api.payment.domain.TariffEntity;
import social.benji.benji_backend_api.payment.repository.PaymentEventOutboxRepository;
import social.benji.benji_backend_api.payment.repository.PaymentIdempotencyKeyRepository;
import social.benji.benji_backend_api.payment.repository.PaymentTransactionRepository;
import social.benji.benji_backend_api.payment.repository.TariffRepository;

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
    private final PaymentTransactionLifecycleService transactionLifecycle;
    private final TariffEligibilityService tariffEligibility;
    private final ObjectMapper objectMapper;

    @Transactional
    public PaymentTransactionEntity createTransaction(UUID userId, CreatePaymentRequest request) {
        ServiceType serviceType = ServiceType.valueOf(request.serviceType().name());
        TariffEntity tariff = tariffRepository
                .findFirstByServiceTypeAndActiveTrueOrderByActivatedAtDesc(serviceType)
                .filter(candidate -> tariffEligibility.isApplicableAt(candidate, Instant.now()))
                .orElseThrow(() -> new IllegalArgumentException("No active tariff for service"));

        PaymentTransactionEntity saved = transactionRepository.saveAndFlush(
                transactionLifecycle.createPending(userId.toString(), serviceType,
                        request.serviceReferenceId(), tariff));
        PaymentIdempotencyKeyEntity key = PaymentIdempotencyKeyEntity.builder()
                .idempotencyKey(request.idempotencyKey())
                .userId(userId.toString())
                .serviceType(serviceType)
                .serviceReferenceId(request.serviceReferenceId())
                .paymentTransactionId(saved.getId())
                .build();
        try {
            idempotencyRepository.saveAndFlush(key);
        } catch (DataIntegrityViolationException e) {
            throw new IdempotencyConflictException(e);
        }
        return saved;
    }

    @Transactional
    public PaymentTransactionEntity persistGatewayMetadata(UUID transactionId, String authority, String gatewayRequestId) {
        PaymentTransactionEntity tx = transactionRepository.findByIdForUpdate(transactionId)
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
        PaymentTransactionEntity tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        return new VerificationClaim(claimedRows == 1, tx, claimToken);
    }

    @Transactional
    public PaymentTransactionEntity persistVerification(UUID transactionId,
                                                        String claimToken,
                                                        PaymentGateway.GatewayVerificationResult result) {
        PaymentTransactionEntity tx = transactionRepository.findByIdForUpdate(transactionId)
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
            transactionLifecycle.markVerifiedSuccess(tx, result.referenceId());
            tx = transactionRepository.saveAndFlush(tx);
            createOutbox(tx, PaymentEventType.PAYMENT_SUCCEEDED);
        } else {
            transactionLifecycle.markFailed(tx, "GATEWAY_VERIFY_FAILED", result.failureReason());
            tx = transactionRepository.saveAndFlush(tx);
            createOutbox(tx, PaymentEventType.PAYMENT_FAILED);
        }
        return tx;
    }

    @Transactional
    public void markVerificationUnknown(UUID transactionId, String claimToken, String error) {
        PaymentTransactionEntity tx = transactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));
        if (tx.getStatus() == PaymentStatus.PENDING && claimToken.equals(tx.getFailureReason())) {
            transactionLifecycle.markUnknown(tx, error);
            transactionRepository.saveAndFlush(tx);
        }
    }

    private void createOutbox(PaymentTransactionEntity tx, PaymentEventType eventType) {
        try {
            Object payload = switch (eventType) {
                case PAYMENT_SUCCEEDED -> new PaymentApplicationService.PaymentSucceededPayload(tx);
                case PAYMENT_FAILED -> new PaymentApplicationService.PaymentFailedPayload(tx);
                case PAYMENT_REFUNDED -> new PaymentApplicationService.PaymentRefundedPayload(tx);
            };
            String json = objectMapper.writeValueAsString(payload);
            outboxRepository.saveAndFlush(PaymentEventOutboxEntity.builder()
                    .eventType(eventType)
                    .aggregateId(tx.getId())
                    .payload(json)
                    .build());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize payment event", e);
        }
    }

    public record VerificationClaim(boolean successfulClaim,
                                    PaymentTransactionEntity transaction,
                                    String claimToken) {
    }

    static class IdempotencyConflictException extends RuntimeException {
        IdempotencyConflictException(Throwable cause) {
            super(cause);
        }
    }
}
