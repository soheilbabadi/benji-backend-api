package social.benji.benji_backend_api.payment.application;

import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.payment.domain.PaymentGateway;
import social.benji.benji_backend_api.payment.domain.PaymentStatus;
import social.benji.benji_backend_api.payment.domain.PaymentTransactionEntity;
import social.benji.benji_backend_api.payment.domain.ServiceType;
import social.benji.benji_backend_api.payment.domain.TariffEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * State machine for {@link PaymentTransactionEntity}. All status changes live here so the
 * entity stays a plain persistence object; callers are services only, never HTTP handlers
 * directly.
 *
 * <p>Every method mutates the passed entity inside the caller's transaction; the caller is
 * responsible for persisting it.</p>
 */
@Service
public class PaymentTransactionLifecycleService {

    /**
     * Creates a new PENDING attempt pricing {@code serviceType/serviceReferenceId} from the given
     * tariff snapshot. The caller must already have validated the active tariff and the business
     * reference; amounts are never accepted from clients.
     */
    public PaymentTransactionEntity createPending(String userId,
                                                  ServiceType serviceType,
                                                  UUID serviceReferenceId,
                                                  TariffEntity tariff) {
        if (userId == null || serviceType == null || serviceReferenceId == null || tariff == null) {
            throw new BenjiCustomException.ValidationException("Cannot create a payment with missing fields");
        }
        Instant now = Instant.now();
        return PaymentTransactionEntity.builder()
                .userId(userId)
                .serviceType(serviceType)
                .serviceReferenceId(serviceReferenceId)
                .tariffId(tariff.getId())
                .amount(tariff.getAmount())
                .currency(tariff.getCurrency())
                .gateway(PaymentGateway.ZARINPAL)
                .status(PaymentStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // ---- State-machine guarded transitions -------------------------------------------------------

    /**
     * Moves this transaction to {@code next}, enforcing {@link PaymentStatus#canTransitionTo}.
     * Illegal moves (e.g. SUCCESS→FAILED from a delayed callback) throw a conflict.
     */
    public void transitionTo(PaymentTransactionEntity transaction, PaymentStatus next) {
        if (transaction.getStatus() == null) {
            throw new BenjiCustomException.ApplicationServerException("Transaction has no status");
        }
        if (!transaction.getStatus().canTransitionTo(next)) {
            throw new BenjiCustomException.DuplicateEntityException(
                    "Illegal payment status transition " + transaction.getStatus() + " -> " + next
                            + " for transaction " + transaction.getPublicToken());
        }
        transaction.setStatus(next);
        touch(transaction);
    }

    /** Records that a gateway redirect was issued for this attempt. */
    public void markInitiated(PaymentTransactionEntity transaction, String authority, String requestId) {
        transaction.setGatewayAuthority(authority);
        transaction.setGatewayRequestId(requestId);
        transaction.setInitiatedAt(Instant.now());
        touch(transaction);
    }

    /** Settles a server-side verified success (result code 100, or 101/102 already-verified). */
    public void markVerifiedSuccess(PaymentTransactionEntity transaction, String gatewayRefId) {
        transitionTo(transaction, PaymentStatus.SUCCESS);
        transaction.setGatewayReferenceId(gatewayRefId);
        transaction.setVerifiedAt(Instant.now());
        transaction.setPaidAt(transaction.getVerifiedAt());
        transaction.setFailureCode(null);
        transaction.setFailureReason(null);
    }

    /** Settles a definitive gateway failure. Never call this for timeouts/uncertain outcomes. */
    public void markFailed(PaymentTransactionEntity transaction, String code, String sanitizedReason) {
        transitionTo(transaction, PaymentStatus.FAILED);
        transaction.setFailureCode(code);
        transaction.setFailureReason(sanitizedReason);
        transaction.setVerifiedAt(Instant.now());
    }

    /** Records an uncertain outcome (timeout / ambiguous response): retry later, never terminal. */
    public void markUnknown(PaymentTransactionEntity transaction, String sanitizedError) {
        transitionTo(transaction, PaymentStatus.UNKNOWN);
        transaction.setVerifyAttempts(transaction.getVerifyAttempts() + 1);
        transaction.setLastVerifyError(sanitize(sanitizedError));
    }

    /** Marks the start of a verification pass (guarded by SELECT … FOR UPDATE elsewhere). */
    public void markVerifying(PaymentTransactionEntity transaction) {
        transitionTo(transaction, PaymentStatus.VERIFYING);
        transaction.setVerifyAttempts(transaction.getVerifyAttempts() + 1);
    }

    /** User abandoned checkout before verification. */
    public void markCancelled(PaymentTransactionEntity transaction, String reason) {
        transitionTo(transaction, PaymentStatus.CANCELLED);
        transaction.setFailureCode("USER_CANCELLED");
        transaction.setFailureReason(reason);
    }

    /** MVP refunds are record-only (decision G): admin confirms the refund happened out-of-band. */
    public void markRefundedRecordOnly(PaymentTransactionEntity transaction,
                                       String gatewayRefundReference,
                                       String adminUserId) {
        transitionTo(transaction, PaymentStatus.REFUNDED);
        transaction.setRefundReferenceId(gatewayRefundReference);
        transaction.setRefundedByUserId(adminUserId);
        transaction.setRefundedAt(Instant.now());
    }

    /** Keeps diagnostics bounded and free of anything resembling credentials. */
    private static String sanitize(String raw) {
        if (raw == null) return null;
        String s = raw.length() > 480 ? raw.substring(0, 480) + "…" : raw;
        return s.replaceAll("(?i)(merchant[_-]?id|authority|token|secret)[=:\\s]+[^&,\\s]+", "$1=[REDACTED]");
    }

    private void touch(PaymentTransactionEntity transaction) {
        transaction.setUpdatedAt(Instant.now());
    }
}
