package social.benji.benji_backend_api.lostfound.service;

import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementReportEntity;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementStatus;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementType;
import social.benji.benji_backend_api.lostfound.domain.LostFoundAdvertisementEntity;
import social.benji.benji_backend_api.lostfound.domain.ReportStatus;
import social.benji.benji_backend_api.lostfound.domain.lifecycle.FoundAdvertisementLifecycle;
import social.benji.benji_backend_api.lostfound.domain.lifecycle.LostAdvertisementLifecycle;

import java.time.Instant;
import java.util.UUID;

/**
 * State-machine service for {@link LostFoundAdvertisementEntity}. All status changes of LOST/FOUND
 * advertisements live here so the entity stays a plain persistence object; callers are always
 * services/schedulers, never HTTP handlers directly.
 *
 * <p>Every method mutates the passed entity inside the caller's transaction; the caller is
 * responsible for persisting it.</p>
 */
@Service
public class AdvertisementLifecycleService {

    /** Approved publication duration: exactly 30 x 24 hours, measured with Instant plusSeconds. */
    public static final long ADVERTISEMENT_TTL_SECONDS = 30L * 24L * 60L * 60L;

    /** Window a LOST advertisement awaits verified payment after moderation approval. */
    private static final long PAYMENT_DEADLINE_SECONDS = 48L * 60L * 60L;

    // ---- Type invariant (defense-in-depth over the DB CHECK constraints) ---------------------

    public void assertTypeConsistency(LostFoundAdvertisementEntity ad) {
        if (ad.getAdvertisementType() == AdvertisementType.LOST && ad.getPetId() == null) {
            throw new BenjiCustomException.ValidationException("LOST advertisement requires a pet reference");
        }
        if (ad.getAdvertisementType() == AdvertisementType.FOUND && ad.getPetId() != null) {
            throw new BenjiCustomException.ValidationException("FOUND advertisement must not reference a pet profile");
        }
    }

    // ---- Independent moderation --------------------------------------------------------------

    public void enterModeration(LostFoundAdvertisementEntity ad) {
        assertTypeConsistency(ad);
        Instant now = Instant.now();
        ad.setUpdatedAt(now);
        if (ad.getAdvertisementType() == AdvertisementType.LOST) {
            ad.setLostLifecycleStatus(LostAdvertisementLifecycle.UNDER_REVIEW);
            ad.setFoundLifecycleStatus(null);
            ad.setStatus(AdvertisementStatus.UNDER_REVIEW);
        } else {
            ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.UNDER_REVIEW);
            ad.setLostLifecycleStatus(null);
            ad.setStatus(AdvertisementStatus.UNDER_REVIEW);
        }
    }

    public void reject(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() == AdvertisementType.LOST) {
            LostAdvertisementLifecycle current = ad.getLostLifecycleStatus();
            if (current != LostAdvertisementLifecycle.UNDER_REVIEW
                    || !current.canTransitionTo(LostAdvertisementLifecycle.REJECTED)) {
                throw new BenjiCustomException.ValidationException("Lost advertisement cannot be rejected");
            }
            ad.setLostLifecycleStatus(LostAdvertisementLifecycle.REJECTED);
        } else {
            FoundAdvertisementLifecycle current = ad.getFoundLifecycleStatus();
            if (current != FoundAdvertisementLifecycle.UNDER_REVIEW
                    || !current.canTransitionTo(FoundAdvertisementLifecycle.REJECTED)) {
                throw new BenjiCustomException.ValidationException("Found advertisement cannot be rejected");
            }
            ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.REJECTED);
        }
        ad.setStatus(AdvertisementStatus.REJECTED);
        ad.setRejectedAt(now);
        ad.setUpdatedAt(now);
    }

    public void resubmit(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() == AdvertisementType.LOST) {
            if (ad.getLostLifecycleStatus() != LostAdvertisementLifecycle.REJECTED) {
                throw new BenjiCustomException.ValidationException("Only rejected Lost advertisements can be resubmitted");
            }
            ad.setLostLifecycleStatus(LostAdvertisementLifecycle.UNDER_REVIEW);
        } else {
            if (ad.getFoundLifecycleStatus() != FoundAdvertisementLifecycle.REJECTED) {
                throw new BenjiCustomException.ValidationException("Only rejected Found advertisements can be resubmitted");
            }
            ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.UNDER_REVIEW);
        }
        ad.setStatus(AdvertisementStatus.UNDER_REVIEW);
        ad.setResubmittedAt(now);
        ad.setUpdatedAt(now);
    }

    public void approve(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() == AdvertisementType.LOST) {
            approveLost(ad, now);
        } else {
            approveFound(ad, now);
        }
    }

    public void approveLost(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() != AdvertisementType.LOST
                || ad.getLostLifecycleStatus() != LostAdvertisementLifecycle.UNDER_REVIEW) {
            throw new BenjiCustomException.ValidationException("Lost advertisement cannot be approved");
        }
        ad.setLostLifecycleStatus(LostAdvertisementLifecycle.PAYMENT_PENDING);
        ad.setStatus(AdvertisementStatus.PAYMENT_PENDING);
        ad.setApprovedAt(now);
        ad.setPaymentDeadlineAt(now.plusSeconds(PAYMENT_DEADLINE_SECONDS));
        ad.setUpdatedAt(now);
    }

    public void approveFound(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() != AdvertisementType.FOUND
                || ad.getFoundLifecycleStatus() != FoundAdvertisementLifecycle.UNDER_REVIEW) {
            throw new BenjiCustomException.ValidationException("Found advertisement cannot be approved");
        }
        ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.PUBLISHED);
        ad.setStatus(AdvertisementStatus.PUBLISHED);
        ad.setApprovedAt(now);
        ad.setPublishedAt(now);
        ad.setExpiresAt(now.plusSeconds(ADVERTISEMENT_TTL_SECONDS));
        ad.setUpdatedAt(now);
    }

    // ---- Independent lifecycle transitions ----------------------------------------------------

    public void publishLostAfterVerifiedPayment(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getAdvertisementType() != AdvertisementType.LOST
                || ad.getLostLifecycleStatus() != LostAdvertisementLifecycle.PAYMENT_PENDING) {
            throw new BenjiCustomException.ValidationException("Lost advertisement is not awaiting verified payment");
        }
        ad.setLostLifecycleStatus(LostAdvertisementLifecycle.PUBLISHED);
        ad.setStatus(AdvertisementStatus.PUBLISHED);
        ad.setPublishedAt(now);
        ad.setExpiresAt(now.plusSeconds(ADVERTISEMENT_TTL_SECONDS));
        ad.setUpdatedAt(now);
    }

    /** Called only by the verified Payment-success event handler. Duplicate delivery is a no-op. */
    public void activateOnVerifiedPayment(LostFoundAdvertisementEntity ad, UUID actingUserId) {
        if (ad.getAdvertisementType() != AdvertisementType.LOST) {
            throw new BenjiCustomException.ValidationException("Only LOST advertisements require payment activation");
        }
        if (!ad.getUserId().equals(actingUserId)) {
            throw new BenjiCustomException.ValidationException("Payment event user does not match advertisement owner");
        }
        if (ad.getLostLifecycleStatus() == LostAdvertisementLifecycle.PUBLISHED) {
            return;
        }
        publishLostAfterVerifiedPayment(ad, Instant.now());
    }

    public void expire(LostFoundAdvertisementEntity ad, Instant now) {
        if (ad.getExpiresAt() == null || now.isBefore(ad.getExpiresAt())) {
            throw new BenjiCustomException.ValidationException("Advertisement has not reached expiry");
        }
        if (ad.getAdvertisementType() == AdvertisementType.LOST
                && ad.getLostLifecycleStatus() == LostAdvertisementLifecycle.PUBLISHED) {
            ad.setLostLifecycleStatus(LostAdvertisementLifecycle.EXPIRED);
            ad.setStatus(AdvertisementStatus.EXPIRED);
        } else if (ad.getAdvertisementType() == AdvertisementType.FOUND
                && ad.getFoundLifecycleStatus() == FoundAdvertisementLifecycle.PUBLISHED) {
            ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.EXPIRED);
            ad.setStatus(AdvertisementStatus.EXPIRED);
        } else {
            throw new BenjiCustomException.ValidationException("Advertisement cannot expire");
        }
        ad.setUpdatedAt(now);
    }

    public void expireIfDue(LostFoundAdvertisementEntity ad, Instant now) {
        expire(ad, now);
    }

    public void deactivate(LostFoundAdvertisementEntity ad, UUID administratorId, String reason, Instant now) {
        if (reason == null || reason.isBlank()) {
            throw new BenjiCustomException.ValidationException("Deactivation reason is required");
        }
        if (ad.getAdvertisementType() == AdvertisementType.LOST
                && ad.getLostLifecycleStatus() == LostAdvertisementLifecycle.PUBLISHED) {
            ad.setLostLifecycleStatus(LostAdvertisementLifecycle.DEACTIVATED);
        } else if (ad.getAdvertisementType() == AdvertisementType.FOUND
                && ad.getFoundLifecycleStatus() == FoundAdvertisementLifecycle.PUBLISHED) {
            ad.setFoundLifecycleStatus(FoundAdvertisementLifecycle.DEACTIVATED);
        } else {
            throw new BenjiCustomException.ValidationException("Only published advertisements can be deactivated");
        }
        ad.setStatus(AdvertisementStatus.DEACTIVATED);
        ad.setHiddenReason(reason);
        ad.setDeactivatedAt(now);
        ad.setUpdatedAt(now);
    }

    public void markResolved(LostFoundAdvertisementEntity ad, UUID resolverUserId, String note) {
        if (!ad.getUserId().equals(resolverUserId)) {
            throw new BenjiCustomException.ResourceUnauthorizedException("Only the owner can resolve an advertisement");
        }
        ad.setResolvedByUserId(resolverUserId);
        ad.setResolutionNote(note);
        ad.setResolvedAt(Instant.now());
    }

    /** Admin-privacy hide: same transition as deactivate but without an administrator identity. */
    public void hide(LostFoundAdvertisementEntity ad, String reason) {
        deactivate(ad, null, reason, Instant.now());
    }

    // ---- Ownership / privacy helpers ---------------------------------------------------------

    /** Ownership is always decided on the principal's id, never on client-supplied owner data. */
    public boolean isOwnedBy(LostFoundAdvertisementEntity ad, UUID candidateUserId) {
        return ad.getUserId() != null && ad.getUserId().equals(candidateUserId);
    }

    // ---- Report moderation --------------------------------------------------------------------

    /** Reports are immutable once reviewed: OPEN -> DISMISSED/ACTIONED only. */
    public void reviewReport(AdvertisementReportEntity report, UUID adminUserId,
                             ReportStatus outcome, String note) {
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new IllegalStateException("Report already reviewed");
        }
        if (outcome == ReportStatus.OPEN) {
            throw new IllegalArgumentException("Review outcome must be DISMISSED or ACTIONED");
        }
        report.setStatus(outcome);
        report.setReviewedByUserId(adminUserId);
        report.setReviewNote(note);
        report.setReviewedAt(Instant.now());
    }
}
