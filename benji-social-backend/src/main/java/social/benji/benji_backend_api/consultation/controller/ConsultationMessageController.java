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
import social.benji.benji_backend_api.consultation.dto.ConsultationMessageDto;
import social.benji.benji_backend_api.consultation.service.ConsultationMessageService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultation-messages")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultation Messages", description = "Creates and manages consultation messages and retrieves messages by consultation or current sender.")
public class ConsultationMessageController {

    private final ConsultationMessageService consultationMessageService;

    @Operation(summary = "Send a consultation message")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationMessageDto> create(@Valid @RequestBody ConsultationMessageDto messageDto) {
        log.info("Creating consultation message");
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationMessageService.create(messageDto));
    }

    @Operation(summary = "Get a consultation message by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationMessageDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching message with id: {}", id);
        return ResponseEntity.ok(consultationMessageService.findById(id));
    }

    @Operation(summary = "List consultation messages")
    @ApiResponse(responseCode = "200", description = "لیست پیام‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationMessageDto>> findAll() {
        return ResponseEntity.ok(consultationMessageService.findAll());
    }

    @Operation(summary = "List messages in a consultation by time")
    @ApiResponse(responseCode = "200", description = "لیست پیام‌ها با موفقیت دریافت شد")
    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<ConsultationMessageDto>> findByConsultationId(@Parameter(description = "شناسه مورد") @PathVariable String consultationId) {
        return ResponseEntity.ok(consultationMessageService.findByConsultationId(consultationId));
    }

    @Operation(summary = "List the current user’s messages in a consultation")
    @ApiResponse(responseCode = "200", description = "لیست پیام‌ها با موفقیت دریافت شد")
    @GetMapping("/consultation/{consultationId}/me")
    public ResponseEntity<List<ConsultationMessageDto>> findMyMessagesByConsultationId(
            @Parameter(description = "شناسه مورد") @PathVariable String consultationId) {
        return ResponseEntity.ok(consultationMessageService.findByConsultationIdAndCurrentSender(consultationId));
    }

    @Operation(summary = "Update a consultation message")

    @PutMapping("/{id}")
    public ResponseEntity<ConsultationMessageDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationMessageDto messageDto) {
        log.info("Updating message with id: {}", id);
        messageDto.setId(id);
        return ResponseEntity.ok(consultationMessageService.update(messageDto));
    }

    @Operation(summary = "Delete a consultation message")

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting message with id: {}", id);
        consultationMessageService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

