package social.benji.benji_backend_api.consultation.service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.exception.BenjiCustomException;

/**
 * Lifecycle behavior of the {@link Consultation} document: publicId identity assignment and the
 * status state machine. The document itself is a plain persistence object (properties only); every
 * rule that used to live on it now lives here, and callers are services/listeners, never HTTP
 * handlers directly.
 *
 * <p>Every method mutates the passed document inside the caller's transaction; the caller is
 * responsible for persisting it.</p>
 */
@Service
public class ConsultationLifecycleService {

    /** Valid status transitions of the consultation lifecycle (source of truth). */
    private static final Map<ConsultationStatus, Set<ConsultationStatus>> VALID_TRANSITIONS = Map.of(
            ConsultationStatus.DRAFT,
            Set.of(ConsultationStatus.PAYMENT_PENDING, ConsultationStatus.CANCELLED),
            ConsultationStatus.PAYMENT_PENDING,
            Set.of(ConsultationStatus.SUBMITTED, ConsultationStatus.PAYMENT_FAILED, ConsultationStatus.CANCELLED),
            ConsultationStatus.SUBMITTED,
            Set.of(ConsultationStatus.UNDER_REVIEW, ConsultationStatus.CANCELLED),
            ConsultationStatus.UNDER_REVIEW,
            Set.of(ConsultationStatus.WAITING_FOR_USER, ConsultationStatus.ANSWERED, ConsultationStatus.CLOSED),
            ConsultationStatus.WAITING_FOR_USER,
            Set.of(ConsultationStatus.UNDER_REVIEW, ConsultationStatus.CANCELLED),
            ConsultationStatus.ANSWERED,
            Set.of(ConsultationStatus.CLOSED),
            ConsultationStatus.CLOSED,
            Set.of(),
            ConsultationStatus.CANCELLED,
            Set.of(),
            ConsultationStatus.PAYMENT_FAILED,
            Set.of(ConsultationStatus.PAYMENT_PENDING, ConsultationStatus.CANCELLED));

    // ---- Identity (publicId) ----------------------------------------------------------------

    /** Fresh external identifier; the MongoDB ObjectId stays the internal storage identifier. */
    public String newPublicId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Assigns a {@code publicId} when the document does not carry one yet (new drafts, legacy
     * rows). Returns {@code true} when a new id was assigned.
     */
    public boolean assignPublicIdIfMissing(Consultation consultation) {
        if (hasPublicId(consultation)) {
            return false;
        }
        consultation.setPublicId(newPublicId());
        return true;
    }

    public boolean hasPublicId(Consultation consultation) {
        return consultation.getPublicId() != null;
    }

    // ---- State machine ----------------------------------------------------------------------

    /** Whether the state machine allows moving from {@code from} to {@code to}. */
    public boolean canTransition(ConsultationStatus from, ConsultationStatus to) {
        if (from == null || to == null) {
            return false;
        }
        if (from == to) {
            return true; // staying in the same state is a no-op, not a transition
        }
        return VALID_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    /**
     * Moves the consultation to {@code next}, rejecting transitions the state machine forbids.
     * Persisting the document remains the caller's responsibility.
     */
    public void transition(Consultation consultation, ConsultationStatus next, Instant now) {
        ConsultationStatus current = consultation.getStatus();
        if (!canTransition(current, next)) {
            throw new BenjiCustomException.ValidationException(
                    "Illegal consultation status transition " + current + " -> " + next);
        }
        consultation.setStatus(next);
        consultation.setUpdatedAt(now);
    }

    /**
     * Verified payment success: a consultation that has not been submitted yet moves to SUBMITTED
     * and returns {@code true}; already SUBMITTED or later lifecycle states never regress and
     * return {@code false}.
     */
    public boolean markSubmitted(Consultation consultation, Instant now) {
        if (isSubmittedOrBeyond(consultation.getStatus())) {
            return false;
        }
        transition(consultation, ConsultationStatus.SUBMITTED, now);
        return true;
    }

    public boolean isSubmittedOrBeyond(ConsultationStatus status) {
        return status == ConsultationStatus.SUBMITTED
                || status == ConsultationStatus.UNDER_REVIEW
                || status == ConsultationStatus.WAITING_FOR_USER
                || status == ConsultationStatus.ANSWERED
                || status == ConsultationStatus.CLOSED;
    }
}
