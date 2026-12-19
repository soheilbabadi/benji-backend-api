package social.benji.benji_backend_api.payment.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.payment.application.PaymentUseCase;
import social.benji.benji_backend_api.payment.application.dto.CreatePaymentRequest;
import social.benji.benji_backend_api.payment.application.dto.PaymentResponse;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Payment", description = "Payment API endpoints")
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentUseCase paymentUseCase;

    @Operation(summary = "Request payment", description = "Executes the requestPayment endpoint.")
    @PostMapping("/request")
    public ResponseEntity<PaymentResponse> requestPayment(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.ok(paymentUseCase.createPayment(principal.id(), request));
    }

    @Operation(summary = "Callback", description = "Executes the callback endpoint.")

    @GetMapping("/callback")
    public ResponseEntity<String> callback(
            @Parameter(description = "authority parameter") @RequestParam("Authority") String authority,
            @Parameter(description = "param parameter") @RequestParam(value = "Status", required = false) String status) {
        paymentUseCase.verifyCallback(authority);
        return ResponseEntity.ok("Payment verification completed");
    }
}
