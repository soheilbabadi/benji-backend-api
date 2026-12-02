package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationPayment;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationProcessedEvent;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.domain.valueobject.PaymentStatus;
import social.benji.benji_backend_api.consultation.listener.ConsultationPaymentSuccessListener;
import social.benji.benji_backend_api.consultation.repository.ConsultationPaymentRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationProcessedEventRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.payment.application.event.PaymentSucceededEvent;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Story5PaymentSuccessListenerTest {

    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private ConsultationPaymentRepository consultationPaymentRepository;
    @Mock
    private ConsultationProcessedEventRepository processedEventRepository;

    @Test
    void successEventForConsultationMovesToSubmittedAndUpdatesProjection() {
        UUID txId = UUID.randomUUID();
        UUID consultationPublicId = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("consultation-1")
                .publicId(consultationPublicId.toString())
                .status(ConsultationStatus.PAYMENT_PENDING)
                .build();

        when(processedEventRepository.existsByConsultationPublicIdAndEventId(
                consultationPublicId.toString(), txId.toString())).thenReturn(false);
        when(consultationRepository.findByPublicId(consultationPublicId.toString())).thenReturn(Optional.of(consultation));
        when(consultationPaymentRepository.findByConsultationId(consultationPublicId.toString()))
                .thenReturn(Optional.empty());

        ConsultationPaymentSuccessListener listener = new ConsultationPaymentSuccessListener(
                consultationRepository, consultationPaymentRepository, processedEventRepository);
        listener.handle(new PaymentSucceededEvent(
                txId,
                UUID.randomUUID(),
                PaidServiceType.EXPERT_CONSULTATION,
                consultationPublicId,
                30000L,
                "IRR",
                "GW-REF"));

        ArgumentCaptor<Consultation> consultationCaptor = ArgumentCaptor.forClass(Consultation.class);
        verify(consultationRepository).save(consultationCaptor.capture());
        assertEquals(ConsultationStatus.SUBMITTED, consultationCaptor.getValue().getStatus());

        ArgumentCaptor<ConsultationPayment> projectionCaptor = ArgumentCaptor.forClass(ConsultationPayment.class);
        verify(consultationPaymentRepository).save(projectionCaptor.capture());
        assertEquals(PaymentStatus.SUCCESS, projectionCaptor.getValue().getStatus());
        assertEquals("GW-REF", projectionCaptor.getValue().getProviderPaymentId());
        assertEquals("30000", projectionCaptor.getValue().getAmount().toPlainString());

        verify(processedEventRepository).save(any(ConsultationProcessedEvent.class));
    }

    @Test
    void duplicateDeliveryDoesNothing() {
        UUID txId = UUID.randomUUID();
        UUID consultationPublicId = UUID.randomUUID();
        when(processedEventRepository.existsByConsultationPublicIdAndEventId(
                consultationPublicId.toString(), txId.toString())).thenReturn(true);

        ConsultationPaymentSuccessListener listener = new ConsultationPaymentSuccessListener(
                consultationRepository, consultationPaymentRepository, processedEventRepository);
        listener.handle(new PaymentSucceededEvent(
                txId, UUID.randomUUID(), PaidServiceType.EXPERT_CONSULTATION,
                consultationPublicId, 1000L, "IRR", "GW-1"));

        verify(consultationRepository, never()).save(any());
        verify(consultationPaymentRepository, never()).save(any());
    }

    @Test
    void wrongServiceTypeIsIgnored() {
        ConsultationPaymentSuccessListener listener = new ConsultationPaymentSuccessListener(
                consultationRepository, consultationPaymentRepository, processedEventRepository);
        listener.handle(new PaymentSucceededEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                PaidServiceType.LOST_PET_ADVERTISEMENT,
                UUID.randomUUID(),
                1000L,
                "IRR",
                "GW-2"));

        verify(processedEventRepository, never()).save(any());
        verify(consultationRepository, never()).save(any());
    }

    @Test
    void nonexistentConsultationDoesNothing() {
        UUID txId = UUID.randomUUID();
        UUID consultationPublicId = UUID.randomUUID();
        when(processedEventRepository.existsByConsultationPublicIdAndEventId(
                consultationPublicId.toString(), txId.toString())).thenReturn(false);
        when(consultationRepository.findByPublicId(consultationPublicId.toString())).thenReturn(Optional.empty());

        ConsultationPaymentSuccessListener listener = new ConsultationPaymentSuccessListener(
                consultationRepository, consultationPaymentRepository, processedEventRepository);
        listener.handle(new PaymentSucceededEvent(
                txId, UUID.randomUUID(), PaidServiceType.EXPERT_CONSULTATION,
                consultationPublicId, 1000L, "IRR", "GW-3"));

        verify(consultationPaymentRepository, never()).save(any());
        verify(processedEventRepository, never()).save(any(ConsultationProcessedEvent.class));
    }

    @Test
    void consultationAlreadyAnsweredIsNotRegressedToSubmitted() {
        UUID txId = UUID.randomUUID();
        UUID consultationPublicId = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("consultation-2")
                .publicId(consultationPublicId.toString())
                .status(ConsultationStatus.ANSWERED)
                .build();
        ConsultationPayment existing = ConsultationPayment.builder()
                .id("projection-1")
                .consultationId(consultationPublicId.toString())
                .build();

        when(processedEventRepository.existsByConsultationPublicIdAndEventId(
                consultationPublicId.toString(), txId.toString())).thenReturn(false);
        when(consultationRepository.findByPublicId(consultationPublicId.toString())).thenReturn(Optional.of(consultation));
        when(consultationPaymentRepository.findByConsultationId(consultationPublicId.toString()))
                .thenReturn(Optional.of(existing));

        ConsultationPaymentSuccessListener listener = new ConsultationPaymentSuccessListener(
                consultationRepository, consultationPaymentRepository, processedEventRepository);
        listener.handle(new PaymentSucceededEvent(
                txId, UUID.randomUUID(), PaidServiceType.EXPERT_CONSULTATION,
                consultationPublicId, 12000L, "IRR", null));

        verify(consultationRepository, never()).save(any());
        ArgumentCaptor<ConsultationPayment> projectionCaptor = ArgumentCaptor.forClass(ConsultationPayment.class);
        verify(consultationPaymentRepository).save(projectionCaptor.capture());
        assertEquals(PaymentStatus.SUCCESS, projectionCaptor.getValue().getStatus());
        assertEquals(txId.toString(), projectionCaptor.getValue().getProviderPaymentId());
        assertNull(projectionCaptor.getValue().getIdempotencyKey());
    }
}
