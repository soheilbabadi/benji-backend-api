package social.benji.benji_backend_api.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.payment.service.PaymentUseCase;
import social.benji.benji_backend_api.payment.service.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.service.dto.PaymentResponse;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Payments", description = "Starts authenticated payment requests and verifies payment-provider callbacks.")
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentUseCase paymentUseCase;

    @Operation(summary = "Create a payment request for the authenticated user")
    @PostMapping("/request")
    public ResponseEntity<PaymentResponse> requestPayment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentUseCase.createPayment(principal.id(), request));
    }

    @Operation(summary = "Verify a payment-provider callback")

    @GetMapping("/callback")
    public ResponseEntity<String> callback(
            @Parameter(description = "authority parameter") @RequestParam("Authority") String authority,
            @Parameter(description = "param parameter") @RequestParam(value = "Status", required = false) String status) {
        paymentUseCase.verifyCallback(authority);
        return ResponseEntity.ok("Payment verification completed");
    }
}
