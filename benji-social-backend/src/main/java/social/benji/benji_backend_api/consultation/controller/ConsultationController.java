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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.AppendConsultationToPetLifeRecordRequest;
import social.benji.benji_backend_api.consultation.dto.ConsultationDto;
import social.benji.benji_backend_api.consultation.service.ConsultationService;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultations", description = "Creates and queries consultations, retrieves owner or assigned-expert views, manages consultation records, and appends consultation results to a pet life record.")
public class ConsultationController {

    private final ConsultationService consultationService;

    @Operation(summary = "Create a consultation")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationDto> create(@Valid @RequestBody ConsultationDto consultationDto) {
        log.info("Creating consultation");
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.create(consultationDto));
    }

    @Operation(summary = "Get a consultation by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching consultation with id: {}", id);
        return ResponseEntity.ok(consultationService.findById(id));
    }

    @Operation(summary = "List consultations")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationDto>> findAll() {
        return ResponseEntity.ok(consultationService.findAll());
    }

    @Operation(summary = "List consultations for the current pet owner")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/owner/me")
    public ResponseEntity<List<ConsultationDto>> findMyOwnerConsultations() {
        return ResponseEntity.ok(consultationService.findMyOwnerConsultations());
    }

    @Operation(summary = "List consultations assigned to the current expert")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/expert/me")
    public ResponseEntity<List<ConsultationDto>> findMyAssignedExpertConsultations() {
        return ResponseEntity.ok(consultationService.findMyAssignedExpertConsultations());
    }

    @Operation(summary = "List consultations by status")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ConsultationDto>> findByStatus(@Parameter(description = "شناسه مورد") @PathVariable ConsultationStatus status) {
        return ResponseEntity.ok(consultationService.findByStatus(status));
    }

    @Operation(summary = "Append a consultation result to a pet life record")

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{publicId}/append-to-pet-life-record")
    public ResponseEntity<EntryResponse> appendToPetLifeRecord(
            @Parameter(description = "شناسه public") @PathVariable String publicId,
            @Valid @RequestBody AppendConsultationToPetLifeRecordRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new social.benji.benji_backend_api.exception.BenjiCustomException.ResourceUnauthorizedException(
                    "Authentication is required");
        }
        log.info("Appending consultation {} answer to pet life record", publicId);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                consultationService.appendToPetLifeRecord(publicId, request, principal.id().toString()));
    }

    @Operation(summary = "Update a consultation")

    @PreAuthorize("hasRole(\'ADMIN\')")
    @PutMapping("/{id}")
    public ResponseEntity<ConsultationDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationDto consultationDto) {
        log.info("Updating consultation with id: {}", id);
        consultationDto.setId(id);
        return ResponseEntity.ok(consultationService.update(consultationDto));
    }

    @Operation(summary = "Delete a consultation")

    @PreAuthorize("hasRole(\'ADMIN\')")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting consultation with id: {}", id);
        consultationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

