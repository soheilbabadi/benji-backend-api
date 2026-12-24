package social.benji.benji_backend_api.payment.service;

import social.benji.benji_backend_api.payment.service.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.service.dto.PaymentResponse;

import java.util.UUID;

public interface PaymentUseCase {
    PaymentResponse createPayment(UUID userId, CreatePaymentRequest request);
    PaymentResponse verifyCallback(String authority);
}
