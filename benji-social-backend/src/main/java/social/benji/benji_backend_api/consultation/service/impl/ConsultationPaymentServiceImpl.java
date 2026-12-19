package social.benji.benji_backend_api.consultation.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.valueobject.PaymentStatus;
import social.benji.benji_backend_api.consultation.dto.ConsultationPaymentDto;
import social.benji.benji_backend_api.consultation.mapper.ConsultationPaymentMapper;
import social.benji.benji_backend_api.consultation.repository.ConsultationPaymentRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.service.ConsultationLifecycleService;
import social.benji.benji_backend_api.consultation.service.ConsultationPaymentService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationPayment;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.payment.application.PaymentApplicationService;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.application.dto.PaymentResponse;
import social.benji.benji_backend_api.payment.domain.ServiceType;
import social.benji.benji_backend_api.payment.domain.TariffEntity;
import social.benji.benji_backend_api.payment.repository.TariffRepository;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultationPaymentServiceImpl implements ConsultationPaymentService {

    private final ConsultationPaymentRepository consultationPaymentRepository;
    private final ConsultationPaymentMapper consultationPaymentMapper;
    private final ConsultationAuthorizationService authorization;
    private final ConsultationRepository consultationRepository;
    private final TariffRepository tariffRepository;
    private final PaymentApplicationService paymentApplicationService;
    private final ConsultationLifecycleService consultationLifecycleService;

    /**
     * Resolves the active EXPERT_CONSULTATION tariff at request time and uses it as the single
     * source of truth for both payment creation and consultation price snapshot.
     */
    @Override
    public ConsultationPaymentDto create(ConsultationPaymentDto paymentDto) {
        if (paymentDto == null || paymentDto.getConsultationId() == null
                || paymentDto.getConsultationId().isBlank()) {
            throw new BenjiCustomException.ValidationException("Consultation ID is required");
        }

        Consultation consultation = consultationRepository.findByPublicId(paymentDto.getConsultationId())
                .or(() -> consultationRepository.findById(paymentDto.getConsultationId()))
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("Consultation not found"));
        authorization.requireOwner(consultation.getId());

        TariffEntity activeTariff = tariffRepository
                .findFirstByServiceTypeAndActiveTrueOrderByActivatedAtDesc(
                        ServiceType.valueOf(PaidServiceType.EXPERT_CONSULTATION.name()))
                .orElseThrow(() -> new BenjiCustomException.ValidationException("NO_ACTIVE_TARIFF"));

        UUID callerId = parseUuid(authorization.callerId(), "Authenticated user ID is not a valid UUID");
        UUID consultationPublicId = parseUuid(consultation.getPublicId(), "Consultation publicId is not a valid UUID");
        String idempotencyKey = resolveIdempotencyKey(paymentDto.getIdempotencyKey());

        PaymentResponse paymentResponse = paymentApplicationService.createPayment(
                callerId,
                new CreatePaymentRequest(
                        PaidServiceType.EXPERT_CONSULTATION,
                        consultationPublicId,
                        idempotencyKey));

        consultation.setPrice(activeTariff.getAmount());
        consultationLifecycleService.transition(
                consultation, ConsultationStatus.PAYMENT_PENDING, java.time.Instant.now());
        consultationRepository.save(consultation);

        return ConsultationPaymentDto.builder()
                .consultationId(consultation.getPublicId())
                .providerPaymentId(null)
                .status(mapStatus(paymentResponse.status()))
                .amount(paymentResponse.amount() == null ? null : BigDecimal.valueOf(paymentResponse.amount()))
                .idempotencyKey(idempotencyKey)
                .gatewayAuthority(paymentResponse.gatewayAuthority())
                .gatewayUrl(paymentResponse.gatewayUrl())
                .build();
    }

    @Override
    public ConsultationPaymentDto findById(String id) {
        ConsultationPayment payment = consultationPaymentRepository.findById(id)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found"));
        authorization.requireOwner(payment.getConsultationId());
        return consultationPaymentMapper.toDto(payment);
    }

    @Override
    public List<ConsultationPaymentDto> findAll() {
        authorization.requireAdmin();
        return consultationPaymentRepository.findAll().stream().map(consultationPaymentMapper::toDto).toList();
    }

    @Override
    public ConsultationPaymentDto findByConsultationId(String consultationId) {
        authorization.requireOwner(consultationId);
        return consultationPaymentRepository.findByConsultationId(consultationId)
                .map(consultationPaymentMapper::toDto)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found for consultationId: " + consultationId));
    }

    @Override
    public ConsultationPaymentDto findByProviderPaymentId(String providerPaymentId) {
        ConsultationPayment payment = consultationPaymentRepository.findByProviderPaymentId(providerPaymentId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found for providerPaymentId: " + providerPaymentId));
        authorization.requireOwner(payment.getConsultationId());
        return consultationPaymentMapper.toDto(payment);
    }

    @Override
    public ConsultationPaymentDto findByIdempotencyKey(String idempotencyKey) {
        ConsultationPayment payment = consultationPaymentRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found for idempotencyKey: " + idempotencyKey));
        authorization.requireOwner(payment.getConsultationId());
        return consultationPaymentMapper.toDto(payment);
    }

    @Override
    public List<ConsultationPaymentDto> findByStatus(PaymentStatus status) {
        authorization.requireAdmin();
        return consultationPaymentRepository.findByStatus(status).stream().map(consultationPaymentMapper::toDto).toList();
    }

    @Override
    public ConsultationPaymentDto update(ConsultationPaymentDto paymentDto) {
        authorization.requireAdmin();
        if (paymentDto == null || paymentDto.getId() == null) {
            throw new BenjiCustomException.ValidationException("Payment ID is required");
        }
        ConsultationPayment existing = consultationPaymentRepository.findById(paymentDto.getId())
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found"));
        existing.setUpdatedAt(java.time.Instant.now());
        return consultationPaymentMapper.toDto(consultationPaymentRepository.save(existing));
    }

    @Override
    public void deleteById(String id) {
        authorization.requireAdmin();
        if (!consultationPaymentRepository.existsById(id)) {
            throw new BenjiCustomException.ResourceNotFoundException("ConsultationPayment not found with id: " + id);
        }
        consultationPaymentRepository.deleteById(id);
    }

    private String resolveIdempotencyKey(String requestedIdempotencyKey) {
        if (requestedIdempotencyKey == null || requestedIdempotencyKey.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return requestedIdempotencyKey;
    }

    private UUID parseUuid(String value, String message) {
        try {
            return UUID.fromString(value);
        } catch (RuntimeException ex) {
            throw new BenjiCustomException.ValidationException(message);
        }
    }

    private PaymentStatus mapStatus(social.benji.benji_backend_api.payment.domain.valueobject.PaymentStatus status) {
        if (status == null) {
            return PaymentStatus.PENDING;
        }
        return switch (status) {
            case SUCCESS -> PaymentStatus.SUCCESS;
            case FAILED -> PaymentStatus.FAILED;
            case CANCELLED -> PaymentStatus.CANCELLED;
            case REFUNDED -> PaymentStatus.REFUNDED;
            case PENDING, VERIFYING, UNKNOWN -> PaymentStatus.PENDING;
        };
    }
}
