package social.benji.benji_backend_api.consultation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.domain.valueobject.PaymentStatus;
import social.benji.benji_backend_api.consultation.dto.ConsultationPaymentDto;
import social.benji.benji_backend_api.consultation.service.ConsultationPaymentService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultation-payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultation Payments", description = "Creates and queries consultation payment records by consultation, provider reference, idempotency key, or payment status, with administrator update and deletion.")
public class ConsultationPaymentController {

    private final ConsultationPaymentService consultationPaymentService;

    @Operation(summary = "Create a consultation payment record")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationPaymentDto> create(@Valid @RequestBody ConsultationPaymentDto paymentDto) {
        log.info("Creating payment for consultationId: {}", paymentDto.getConsultationId());
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationPaymentService.create(paymentDto));
    }

    @Operation(summary = "Get a consultation payment by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationPaymentDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching payment with id: {}", id);
        return ResponseEntity.ok(consultationPaymentService.findById(id));
    }

    @Operation(summary = "List consultation payment records")
    @ApiResponse(responseCode = "200", description = "لیست پرداخت‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationPaymentDto>> findAll() {
        return ResponseEntity.ok(consultationPaymentService.findAll());
    }

    @Operation(summary = "Get the payment for a consultation")

    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<ConsultationPaymentDto> findByConsultationId(@Parameter(description = "شناسه مورد") @PathVariable String consultationId) {
        return ResponseEntity.ok(consultationPaymentService.findByConsultationId(consultationId));
    }

    @Operation(summary = "Get a payment by provider reference")

    @GetMapping("/provider/{providerPaymentId}")
    public ResponseEntity<ConsultationPaymentDto> findByProviderPaymentId(@Parameter(description = "شناسه مورد") @PathVariable String providerPaymentId) {
        return ResponseEntity.ok(consultationPaymentService.findByProviderPaymentId(providerPaymentId));
    }

    @Operation(summary = "Get a payment by idempotency key")

    @GetMapping("/idempotency/{idempotencyKey}")
    public ResponseEntity<ConsultationPaymentDto> findByIdempotencyKey(@Parameter(description = "شناسه مورد") @PathVariable String idempotencyKey) {
        return ResponseEntity.ok(consultationPaymentService.findByIdempotencyKey(idempotencyKey));
    }

    @Operation(summary = "List consultation payments by status")
    @ApiResponse(responseCode = "200", description = "لیست پرداخت‌ها با موفقیت دریافت شد")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ConsultationPaymentDto>> findByStatus(@Parameter(description = "شناسه مورد") @PathVariable PaymentStatus status) {
        return ResponseEntity.ok(consultationPaymentService.findByStatus(status));
    }

    @Operation(summary = "Update a consultation payment record")

    @PreAuthorize("hasRole(\'ADMIN\')")
    @PutMapping("/{id}")
    public ResponseEntity<ConsultationPaymentDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationPaymentDto paymentDto) {
        log.info("Updating payment with id: {}", id);
        paymentDto.setId(id);
        return ResponseEntity.ok(consultationPaymentService.update(paymentDto));
    }

    @Operation(summary = "Delete a consultation payment record")

    @PreAuthorize("hasRole(\'ADMIN\')")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting payment with id: {}", id);
        consultationPaymentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

