package social.benji.benji_backend_api.payment.infrastructure.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.payment.domain.PaymentEventOutboxEntity;
import social.benji.benji_backend_api.payment.repository.PaymentEventOutboxRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentOutboxProcessor {

    private static final int BATCH_SIZE = 50;

    private final PaymentEventOutboxRepository outboxRepository;
    private final PaymentOutboxDispatchService dispatchService;
    @org.springframework.beans.factory.annotation.Value("${app.payment.outbox.max-retries:10}")
    private int maxRetries;

    @Scheduled(fixedDelayString = "${app.payment.outbox.fixed-delay-ms:5000}")
    public void processPendingEvents() {
        for (PaymentEventOutboxEntity event
                : outboxRepository.findAllByProcessedFalseOrderByOccurredAtAsc(PageRequest.of(0, BATCH_SIZE))) {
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
