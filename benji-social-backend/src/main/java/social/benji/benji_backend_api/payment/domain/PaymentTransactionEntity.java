package social.benji.benji_backend_api.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import social.benji.benji_backend_api.exception.BenjiCustomException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * A single payment attempt for a business operation of another Benji module.
 *
 * <p>Design rules encoded here (all approved):</p>
 * <ul>
 *   <li><b>Cross-module reference is generic:</b> {@code serviceType} + {@code serviceReferenceId}
 *       only — no FK to Lost &amp; Found / Consultation tables, no knowledge of their lifecycles.</li>
 *   <li><b>Money snapshot:</b> {@code amount}/{@code currency} are copied from the tariff at
 *       creation and never change when tariffs change. Integer IRR Rials, NUMERIC(19,0), BigDecimal.</li>
 *   <li><b>Attempts = separate transactions</b> (decision C); DB partial unique indexes guarantee
 *       ≤1 in-flight and ≤1 SUCCESS row per business operation.</li>
 *   <li><b>Status changes go exclusively through
 *       {@link social.benji.benji_backend_api.payment.application.PaymentTransactionLifecycleService},
 *       which enforces the state machine ({@link PaymentStatus#canTransitionTo}); a verified SUCCESS
 *       can never be demoted by a duplicate/delayed callback.</li>
 *   <li><b>Optimistic locking</b> via {@link #version}; the verify path additionally takes a
 *       pessimistic row lock (SELECT … FOR UPDATE) so concurrent callbacks serialize.</li>
 * </ul>
 */
@Entity
@Audited
@Table(name = "payment_transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /** Client-facing identifier used in REST paths; the internal PK is never exposed. */
    @Column(name = "public_token", nullable = false, updatable = false, unique = true)
    @Builder.Default
    private UUID publicToken = UUID.randomUUID();

    /**
     * Owner. Stored as plain UUID: no FK into the user module (modular-monolith boundary).
     * String because users are identified by VARCHAR ids in this schema; payment never joins
     * to the user table, it only compares ownership values.
     */
    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false, length = 64)
    private ServiceType serviceType;

    /** ID of the business object being paid for (ad id, consultation id…). No FK by design. */
    @Column(name = "service_reference_id", nullable = false)
    private UUID serviceReferenceId;

    // ---- Tariff snapshot (immutable after creation) ----------------------------------------

    @Column(name = "tariff_id", nullable = false)
    private UUID tariffId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 0)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = CurrencyCodes.IRR;

    // ---- Gateway ---------------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "gateway", nullable = false, length = 32)
    @Builder.Default
    private PaymentGateway gateway = PaymentGateway.ZARINPAL;

    /** ZarinPal authority (UUID string). Unique across rows → gateway-side idempotency anchor. */
    @Column(name = "gateway_authority", length = 100)
    private String gatewayAuthority;

    /** ZarinPal ref_id returned on successful verification. */
    @Column(name = "gateway_reference_id", length = 100)
    private String gatewayReferenceId;

    /** Correlation id of the gateway request call, for support/tracing. */
    @Column(name = "gateway_request_id", length = 100)
    private String gatewayRequestId;

    // ---- Status & lifecycle ------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "initiated_at")
    private Instant initiatedAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "refunded_at")
    private Instant refundedAt;

    // ---- Diagnostics (sanitized; NEVER merchant secrets or card data) -------------------------

    @Column(name = "failure_code", length = 64)
    private String failureCode;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "diagnostic_info")
    private String diagnosticInfo;

    @Column(name = "verify_attempts", nullable = false)
    @Builder.Default
    private int verifyAttempts = 0;

    @Column(name = "last_verify_error", length = 512)
    private String lastVerifyError;

    // ---- Refund (MVP: record-only, decision G) -------------------------------------------------

    @Column(name = "refund_reference_id", length = 100)
    private String refundReferenceId;

    @Column(name = "refunded_by_user_id", length = 64)
    private String refundedByUserId;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
