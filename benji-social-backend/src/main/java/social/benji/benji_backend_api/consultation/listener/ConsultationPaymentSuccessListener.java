package social.benji.benji_backend_api.consultation.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationPayment;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationProcessedEvent;
import social.benji.benji_backend_api.consultation.domain.valueobject.PaymentStatus;
import social.benji.benji_backend_api.consultation.repository.ConsultationPaymentRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationProcessedEventRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.service.ConsultationLifecycleService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.payment.application.event.PaymentSucceededEvent;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;

import java.math.BigDecimal;
import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConsultationPaymentSuccessListener {

    private static final String PAYMENT_SUCCEEDED = "PAYMENT_SUCCEEDED";

    private final ConsultationRepository consultationRepository;
    private final ConsultationPaymentRepository consultationPaymentRepository;
    private final ConsultationProcessedEventRepository consultationProcessedEventRepository;
    private final ConsultationLifecycleService consultationLifecycleService;

    @EventListener
    public void handle(PaymentSucceededEvent event) {
        if (event.serviceType() != PaidServiceType.EXPERT_CONSULTATION) {
            return;
        }

        String consultationPublicId = event.serviceReferenceId() == null
                ? null
                : event.serviceReferenceId().toString();
        if (consultationPublicId == null || consultationPublicId.isBlank()) {
            log.warn("Skipping consultation payment success with missing serviceReferenceId, eventId={}",
                    event.transactionId());
            return;
        }

        String eventId = event.transactionId() == null ? null : event.transactionId().toString();
        if (eventId == null || eventId.isBlank()) {
            log.warn("Skipping consultation payment success for publicId={} with missing transactionId",
                    consultationPublicId);
            return;
        }

        if (consultationProcessedEventRepository.existsByConsultationPublicIdAndEventId(consultationPublicId, eventId)) {
            log.info("Consultation payment success already processed, publicId={}, eventId={}",
                    consultationPublicId, eventId);
            return;
        }

        Consultation consultation = consultationRepository.findByPublicId(consultationPublicId).orElse(null);
        if (consultation == null) {
            log.warn("Consultation not found for payment success event, publicId={}, eventId={}",
                    consultationPublicId, eventId);
            return;
        }

        Instant now = Instant.now();
        try {
            if (consultationLifecycleService.markSubmitted(consultation, now)) {
                consultationRepository.save(consultation);
            } else {
                log.info("Consultation already submitted or beyond, publicId={}, status={}, eventId={}",
                        consultationPublicId, consultation.getStatus(), eventId);
            }
        } catch (BenjiCustomException.ValidationException e) {
            log.warn("Ignoring payment success for consultation {}, status={}, eventId={}: {}",
                    consultationPublicId, consultation.getStatus(), eventId, e.getMessage());
        }

        ConsultationPayment projection = consultationPaymentRepository.findByConsultationId(consultationPublicId)
                .orElseGet(() -> ConsultationPayment.builder()
                        .consultationId(consultationPublicId)
                        .createdAt(now)
                        .build());
        projection.setProviderPaymentId(resolveProviderPaymentId(event));
        projection.setStatus(PaymentStatus.SUCCESS);
        projection.setAmount(event.amount() == null ? null : BigDecimal.valueOf(event.amount()));
        projection.setUpdatedAt(now);
        projection.setPaidAt(now);
        consultationPaymentRepository.save(projection);

        consultationProcessedEventRepository.save(ConsultationProcessedEvent.builder()
                .consultationPublicId(consultationPublicId)
                .eventId(eventId)
                .eventType(PAYMENT_SUCCEEDED)
                .processedAt(now)
                .build());
    }

    private String resolveProviderPaymentId(PaymentSucceededEvent event) {
        if (event.gatewayReferenceId() != null && !event.gatewayReferenceId().isBlank()) {
            return event.gatewayReferenceId();
        }
        return event.transactionId() == null ? null : event.transactionId().toString();
    }
}
