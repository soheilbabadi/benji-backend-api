package social.benji.benji_backend_api.payment.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import social.benji.benji_backend_api.payment.application.event.PaymentSucceededEvent;
import social.benji.benji_backend_api.payment.domain.model.PaymentEventOutbox;
import social.benji.benji_backend_api.payment.domain.model.PaymentTransaction;
import social.benji.benji_backend_api.payment.domain.repository.PaymentEventOutboxRepository;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentEventType;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentOutboxTest {

    private PaymentEventOutboxRepository repository;
    private ApplicationEventPublisher publisher;
    private PaymentOutboxDispatchService dispatchService;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentEventOutboxRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        dispatchService = new PaymentOutboxDispatchService(repository, publisher, new ObjectMapper());
        ReflectionTestUtils.setField(dispatchService, "maxRetries", 10);
        ReflectionTestUtils.setField(dispatchService, "initialBackoffMs", 100L);
    }

    @Test
    void outboxEventHasCorrectTypeAggregateAndPayload() {
        UUID transactionId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(transactionId);

        assertEquals(PaymentEventType.PAYMENT_SUCCEEDED, event.getEventType());
        assertEquals(transactionId, event.getAggregateId());
        assertEquals("PaymentTransaction", event.getAggregateType());
        assertTrue(event.getPayload().contains(transactionId.toString()));
    }

    @Test
    void dispatchPublishesPaymentSucceededEvent() throws Exception {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(repository.save(any(PaymentEventOutbox.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Thread.sleep(150L);
        dispatchService.dispatch(eventId);

        verify(publisher).publishEvent(any(PaymentSucceededEvent.class));
    }

    @Test
    void dispatchMarksEventProcessed() throws Exception {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(repository.save(any(PaymentEventOutbox.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Thread.sleep(150L);
        dispatchService.dispatch(eventId);

        assertTrue(event.isProcessed());
        verify(repository).save(event);
    }

    @Test
    void dispatchDoesNotProcessAlreadyProcessedEvent() throws Exception {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        event.markProcessed();
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        dispatchService.dispatch(eventId);

        verify(publisher, never()).publishEvent(any());
        verify(repository, never()).save(any());
    }

    @Test
    void dispatchDoesNotProcessEventExceedingMaxRetries() throws Exception {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        for (int i = 0; i < 10; i++) {
            event.markFailed("failure");
        }
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        dispatchService.dispatch(eventId);

        verify(publisher, never()).publishEvent(any());
        verify(repository, never()).save(any());
    }

    @Test
    void dispatchRespectsBackoff() throws Exception {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        event.markFailed("failure");
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        dispatchService.dispatch(eventId);

        verify(publisher, never()).publishEvent(any());
        verify(repository, never()).save(any());
    }

    @Test
    void markFailedIncrementsRetryCountAndStoresLastError() {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));
        when(repository.save(any(PaymentEventOutbox.class))).thenAnswer(invocation -> invocation.getArgument(0));

        dispatchService.markFailed(eventId, new RuntimeException("listener failed"));

        assertEquals(1, event.getRetryCount());
        assertEquals("listener failed", event.getLastError());
        verify(repository).save(event);
    }

    @Test
    void markFailedDoesNotProcessAlreadyProcessedEvent() {
        UUID eventId = UUID.randomUUID();
        PaymentEventOutbox event = succeededOutboxEvent(UUID.randomUUID());
        event.markProcessed();
        when(repository.findByIdForUpdate(eventId)).thenReturn(Optional.of(event));

        dispatchService.markFailed(eventId, new RuntimeException("failure"));

        assertTrue(event.isProcessed());
        verify(repository, never()).save(any());
    }

    private PaymentEventOutbox succeededOutboxEvent(UUID transactionId) {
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
                """.formatted(transactionId, UUID.randomUUID(), UUID.randomUUID());
        return new PaymentEventOutbox(PaymentEventType.PAYMENT_SUCCEEDED, transactionId, payload);
    }
}
