package social.benji.benji_backend_api.payment.application;

import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.payment.domain.TariffEntity;

import java.time.Instant;

/**
 * Eligibility rules for {@link TariffEntity}. Kept out of the entity so it stays a plain
 * persistence object; callers are services only.
 */
@Service
public class TariffEligibilityService {

    /**
     * Whether this tariff may price NEW payments right now. The DB partial unique index is the
     * authoritative "one active per service" guard; this additionally honours the validity window
     * so a scheduled-but-not-yet-effective or expired tariff is never used even if an operator
     * forgot to flip {@code is_active}.
     */
    public boolean isApplicableAt(TariffEntity tariff, Instant instant) {
        if (!tariff.isActive()) return false;
        if (tariff.getEffectiveFrom() != null && instant.isBefore(tariff.getEffectiveFrom())) return false;
        if (tariff.getEffectiveTo() != null && !instant.isBefore(tariff.getEffectiveTo())) return false;
        return true;
    }
}
