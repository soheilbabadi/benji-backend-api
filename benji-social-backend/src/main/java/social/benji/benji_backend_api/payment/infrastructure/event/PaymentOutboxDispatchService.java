package social.benji.benji_backend_api.payment.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.payment.application.PaymentOutboxLifecycleService;
import social.benji.benji_backend_api.payment.application.event.PaymentSucceededEvent;
import social.benji.benji_backend_api.payment.domain.PaymentEventOutboxEntity;
import social.benji.benji_backend_api.payment.domain.PaymentEventType;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;
import social.benji.benji_backend_api.payment.repository.PaymentEventOutboxRepository;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class PaymentOutboxDispatchService {

    private final PaymentEventOutboxRepository outboxRepository;
    private final PaymentOutboxLifecycleService outboxLifecycle;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;
    @Value("${app.payment.outbox.max-retries:10}")
    private int maxRetries;
    @Value("${app.payment.outbox.initial-backoff-ms:5000}")
    private long initialBackoffMs;

    @Transactional
    public void dispatch(UUID eventId) throws Exception {
        PaymentEventOutboxEntity event = outboxRepository.findByIdForUpdate(eventId).orElse(null);
        if (event == null || event.isProcessed()) {
            return;
        }
        if (event.getRetryCount() >= maxRetries || !isReadyForRetry(event, Instant.now())) {
            return;
        }
        publish(event);
        outboxLifecycle.markProcessed(event);
        outboxRepository.save(event);
    }

    @Transactional
    public void markFailed(UUID eventId, Exception failure) {
        outboxRepository.findByIdForUpdate(eventId).ifPresent(event -> {
            if (event.isProcessed() || event.getRetryCount() >= maxRetries) {
                return;
            }
            outboxLifecycle.markFailure(event, sanitizeFailure(failure));
            outboxRepository.save(event);
        });
    }

    private void publish(PaymentEventOutboxEntity event) throws Exception {
        if (event.getEventType() == PaymentEventType.PAYMENT_SUCCEEDED) {
            PaymentSucceededPayload payload =
                    objectMapper.readValue(event.getPayload(), PaymentSucceededPayload.class);
            eventPublisher.publishEvent(new PaymentSucceededEvent(
                    payload.transactionId(), payload.userId(), payload.serviceType(),
                    payload.serviceReferenceId(), payload.amount(), payload.currency(),
                    payload.gatewayReferenceId()));
        }
    }

    private boolean isReadyForRetry(PaymentEventOutboxEntity event, Instant now) {
        long backoff = Math.min(300_000L,
                Math.max(100L, initialBackoffMs) * (1L << Math.max(0, event.getRetryCount())));
        return !event.getOccurredAt().plusMillis(backoff).isAfter(now);
    }

    private String sanitizeFailure(Exception failure) {
        String message = failure == null ? "Unknown dispatch failure" : failure.getMessage();
        if (message == null || message.isBlank()) {
            message = failure.getClass().getSimpleName();
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    record PaymentSucceededPayload(
            UUID transactionId,
            UUID userId,
            PaidServiceType serviceType,
            UUID serviceReferenceId,
            Long amount,
            String currency,
            String gatewayReferenceId
    ) {}
}
