package social.benji.benji_backend_api.payment.application;

import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.payment.domain.PaymentEventOutboxEntity;

import java.time.Instant;

/**
 * State transitions for {@link PaymentEventOutboxEntity} rows. Kept out of the entity so it
 * stays a plain persistence object; callers are services only and own the transaction.
 */
@Service
public class PaymentOutboxLifecycleService {

    public void markProcessed(PaymentEventOutboxEntity event) {
        event.setProcessed(true);
        event.setProcessedAt(Instant.now());
    }

    public void markFailure(PaymentEventOutboxEntity event, String error) {
        event.setRetryCount(event.getRetryCount() + 1);
        event.setLastError(error != null && error.length() > 500 ? error.substring(0, 500) : error);
    }
}
