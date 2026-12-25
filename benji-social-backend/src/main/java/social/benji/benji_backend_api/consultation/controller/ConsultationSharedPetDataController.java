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
import social.benji.benji_backend_api.consultation.domain.valueobject.PetDataType;
import social.benji.benji_backend_api.consultation.dto.ConsultationSharedPetDataDto;
import social.benji.benji_backend_api.consultation.service.ConsultationSharedPetDataService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultation-shared-pet-data")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consultation Shared Pet Data", description = "Stores and retrieves pet data shared with consultations, filtered by consultation and data type.")
public class ConsultationSharedPetDataController {

    private final ConsultationSharedPetDataService consultationSharedPetDataService;

    @Operation(summary = "Share pet data with a consultation")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationSharedPetDataDto> create(@Valid @RequestBody ConsultationSharedPetDataDto sharedPetDataDto) {
        log.info("Creating shared pet data for consultationId: {}", sharedPetDataDto.getConsultationId());
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationSharedPetDataService.create(sharedPetDataDto));
    }

    @Operation(summary = "Get shared pet data by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationSharedPetDataDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching shared pet data with id: {}", id);
        return ResponseEntity.ok(consultationSharedPetDataService.findById(id));
    }

    @Operation(summary = "List shared pet data records")
    @ApiResponse(responseCode = "200", description = "لیست داده‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationSharedPetDataDto>> findAll() {
        return ResponseEntity.ok(consultationSharedPetDataService.findAll());
    }

    @Operation(summary = "List pet data shared with a consultation")
    @ApiResponse(responseCode = "200", description = "لیست داده‌ها با موفقیت دریافت شد")
    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<ConsultationSharedPetDataDto>> findByConsultationId(@Parameter(description = "شناسه مورد") @PathVariable String consultationId) {
        return ResponseEntity.ok(consultationSharedPetDataService.findByConsultationId(consultationId));
    }

    @Operation(summary = "Get shared pet data by consultation and type")

    @GetMapping("/consultation/{consultationId}/type/{dataType}")
    public ResponseEntity<ConsultationSharedPetDataDto> findByConsultationIdAndDataType(
            @Parameter(description = "شناسه consultation") @PathVariable String consultationId,
            @Parameter(description = "شناسه مورد") @PathVariable PetDataType dataType) {
        return ResponseEntity.ok(consultationSharedPetDataService.findByConsultationIdAndDataType(consultationId, dataType));
    }

    @Operation(summary = "Update shared pet data")

    @PutMapping("/{id}")
    public ResponseEntity<ConsultationSharedPetDataDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationSharedPetDataDto sharedPetDataDto) {
        log.info("Updating shared pet data with id: {}", id);
        sharedPetDataDto.setId(id);
        return ResponseEntity.ok(consultationSharedPetDataService.update(sharedPetDataDto));
    }

    @Operation(summary = "Delete a shared pet data record")

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting shared pet data with id: {}", id);
        consultationSharedPetDataService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
