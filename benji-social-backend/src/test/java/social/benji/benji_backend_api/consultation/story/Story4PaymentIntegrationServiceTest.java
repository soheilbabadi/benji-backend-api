package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.ConsultationPaymentDto;
import social.benji.benji_backend_api.consultation.mapper.ConsultationPaymentMapper;
import social.benji.benji_backend_api.consultation.repository.ConsultationPaymentRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;
import social.benji.benji_backend_api.consultation.security.ConsultationAuthorizationService;
import social.benji.benji_backend_api.consultation.service.impl.ConsultationPaymentServiceImpl;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.payment.application.PaymentApplicationService;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.application.dto.PaymentResponse;
import social.benji.benji_backend_api.payment.domain.model.Tariff;
import social.benji.benji_backend_api.payment.domain.repository.TariffRepository;
import social.benji.benji_backend_api.payment.domain.valueobject.Money;
import social.benji.benji_backend_api.payment.domain.valueobject.PaidServiceType;
import social.benji.benji_backend_api.payment.domain.valueobject.PaymentStatus;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Story4PaymentIntegrationServiceTest {

    @Mock
    private ConsultationPaymentRepository consultationPaymentRepository;
    @Mock
    private ConsultationPaymentMapper consultationPaymentMapper;
    @Mock
    private ConsultationAuthorizationService authorizationService;
    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private TariffRepository tariffRepository;
    @Mock
    private PaymentApplicationService paymentApplicationService;

    private ConsultationPaymentServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ConsultationPaymentServiceImpl(
                consultationPaymentRepository,
                consultationPaymentMapper,
                authorizationService,
                consultationRepository,
                tariffRepository,
                paymentApplicationService);
    }

    @Test
    void create_createsPaymentTransactionAndMovesConsultationToPaymentPending() {
        UUID publicId = UUID.randomUUID();
        UUID caller = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("mongo-consultation-id")
                .publicId(publicId.toString())
                .ownerId(caller.toString())
                .status(ConsultationStatus.DRAFT)
                .build();
        Tariff activeTariff = new Tariff(PaidServiceType.EXPERT_CONSULTATION, Money.fromRials(new BigDecimal("125000")));
        PaymentResponse paymentResponse = new PaymentResponse(
                UUID.randomUUID(),
                PaymentStatus.PENDING,
                125000L,
                "IRR",
                "AUTH-123",
                "https://gateway/pay/AUTH-123");

        when(consultationRepository.findByPublicId(publicId.toString())).thenReturn(Optional.of(consultation));
        when(tariffRepository.findByServiceTypeAndActiveTrue(PaidServiceType.EXPERT_CONSULTATION))
                .thenReturn(Optional.of(activeTariff));
        when(authorizationService.callerId()).thenReturn(caller.toString());
        when(paymentApplicationService.createPayment(eq(caller), any(CreatePaymentRequest.class)))
                .thenReturn(paymentResponse);
        when(consultationRepository.save(any(Consultation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConsultationPaymentDto result = service.create(ConsultationPaymentDto.builder()
                .consultationId(publicId.toString())
                .build());

        ArgumentCaptor<CreatePaymentRequest> requestCaptor = ArgumentCaptor.forClass(CreatePaymentRequest.class);
        verify(paymentApplicationService).createPayment(eq(caller), requestCaptor.capture());
        CreatePaymentRequest request = requestCaptor.getValue();
        assertEquals(PaidServiceType.EXPERT_CONSULTATION, request.serviceType());
        assertEquals(publicId, request.serviceReferenceId());
        assertNotNull(request.idempotencyKey());

        ArgumentCaptor<Consultation> consultationCaptor = ArgumentCaptor.forClass(Consultation.class);
        verify(consultationRepository).save(consultationCaptor.capture());
        Consultation persisted = consultationCaptor.getValue();
        assertEquals(ConsultationStatus.PAYMENT_PENDING, persisted.getStatus());
        assertEquals(new BigDecimal("125000"), persisted.getPrice());

        assertNull(result.getProviderPaymentId());
        assertEquals("AUTH-123", result.getGatewayAuthority());
        assertEquals("https://gateway/pay/AUTH-123", result.getGatewayUrl());
    }

    @Test
    void create_withoutActiveTariffThrowsNoActiveTariff() {
        UUID publicId = UUID.randomUUID();
        Consultation consultation = Consultation.builder()
                .id("mongo-consultation-id")
                .publicId(publicId.toString())
                .ownerId(UUID.randomUUID().toString())
                .status(ConsultationStatus.DRAFT)
                .build();
        when(consultationRepository.findByPublicId(publicId.toString())).thenReturn(Optional.of(consultation));
        when(tariffRepository.findByServiceTypeAndActiveTrue(PaidServiceType.EXPERT_CONSULTATION))
                .thenReturn(Optional.empty());

        BenjiCustomException.ValidationException exception = assertThrows(
                BenjiCustomException.ValidationException.class,
                () -> service.create(ConsultationPaymentDto.builder().consultationId(publicId.toString()).build()));

        assertEquals("NO_ACTIVE_TARIFF", exception.getMessage());
    }
}
