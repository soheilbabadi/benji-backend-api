package social.benji.benji_backend_api.payment.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import social.benji.benji_backend_api.payment.application.event.PaymentSucceededEvent;
import social.benji.benji_backend_api.payment.domain.model.PaymentEventOutbox;
import social.benji.benji_backend_api.payment.domain.repository.PaymentEventOutboxRepository;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentEventType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class Story6OutboxRetryTest {

    @Test
    void listenerFailureMarksFailedAndNextPollRetriesSuccessfully() throws Exception {
        PaymentEventOutboxRepository repository = mock(PaymentEventOutboxRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        PaymentEventOutbox event = paymentSucceededEvent();

        when(repository.findTop50ByProcessedFalseOrderByOccurredAtAsc()).thenReturn(List.of(event));
        when(repository.findByIdForUpdate(event.getId())).thenReturn(Optional.of(event));
        when(repository.save(any(PaymentEventOutbox.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new RuntimeException("listener failed")).doNothing()
                .when(publisher).publishEvent(org.mockito.ArgumentMatchers.any(PaymentSucceededEvent.class));

        PaymentOutboxDispatchService dispatchService = new PaymentOutboxDispatchService(
                repository, publisher, new ObjectMapper());
        ReflectionTestUtils.setField(dispatchService, "maxRetries", 10);
        ReflectionTestUtils.setField(dispatchService, "initialBackoffMs", 100L);

        PaymentOutboxProcessor processor = new PaymentOutboxProcessor(repository, dispatchService);
        ReflectionTestUtils.setField(processor, "maxRetries", 10);

        Thread.sleep(150L);
        processor.processPendingEvents();
        assertFalse(event.isProcessed());
        assertTrue(event.getRetryCount() >= 1);

        Thread.sleep(250L);
        processor.processPendingEvents();

        assertTrue(event.isProcessed());
    }

    @Test
    void maxRetryLimitSkipsFurtherDispatchAttempts() {
        PaymentEventOutboxRepository repository = mock(PaymentEventOutboxRepository.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
        PaymentEventOutbox event = paymentSucceededEvent();
        event.markFailed("first failure");

        when(repository.findTop50ByProcessedFalseOrderByOccurredAtAsc()).thenReturn(List.of(event));

        PaymentOutboxDispatchService dispatchService = new PaymentOutboxDispatchService(
                repository, publisher, new ObjectMapper());
        ReflectionTestUtils.setField(dispatchService, "maxRetries", 1);
        ReflectionTestUtils.setField(dispatchService, "initialBackoffMs", 100L);

        PaymentOutboxProcessor processor = new PaymentOutboxProcessor(repository, dispatchService);
        ReflectionTestUtils.setField(processor, "maxRetries", 1);

        processor.processPendingEvents();

        verify(publisher, never()).publishEvent(any());
        assertFalse(event.isProcessed());
    }

    private PaymentEventOutbox paymentSucceededEvent() {
        UUID txId = UUID.randomUUID();
        String payload = """
                {
                  "transactionId":"%s",
                  "userId":"%s",
                  "serviceType":"EXPERT_CONSULTATION",
                  "serviceReferenceId":"%s",
                  "amount":22000,
                  "currency":"IRR",
                  "gatewayReferenceId":"GW-REF"
                }
                """.formatted(txId, UUID.randomUUID(), UUID.randomUUID());
        return new PaymentEventOutbox(PaymentEventType.PAYMENT_SUCCEEDED, txId, payload);
    }
}
