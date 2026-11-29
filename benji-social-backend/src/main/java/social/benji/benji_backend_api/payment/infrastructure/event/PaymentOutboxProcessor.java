package social.benji.benji_backend_api.payment.infrastructure.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.payment.domain.model.PaymentEventOutbox;
import social.benji.benji_backend_api.payment.domain.repository.PaymentEventOutboxRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentOutboxProcessor {

    private final PaymentEventOutboxRepository outboxRepository;
    private final PaymentOutboxDispatchService dispatchService;
    @org.springframework.beans.factory.annotation.Value("${app.payment.outbox.max-retries:10}")
    private int maxRetries;

    @Scheduled(fixedDelayString = "${app.payment.outbox.fixed-delay-ms:5000}")
    public void processPendingEvents() {
        for (PaymentEventOutbox event : outboxRepository.findTop50ByProcessedFalseOrderByOccurredAtAsc()) {
            if (event.getRetryCount() >= maxRetries) {
                continue;
            }
            try {
                dispatchService.dispatch(event.getId());
            } catch (Exception e) {
                dispatchService.markFailed(event.getId(), e);
                log.warn("Payment outbox event dispatch failed; transaction={}, retry={}",
                        event.getAggregateId(), event.getRetryCount() + 1, e);
            }
        }
    }
}
