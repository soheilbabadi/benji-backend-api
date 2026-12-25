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
import social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus;
import social.benji.benji_backend_api.consultation.dto.ExpertProfileDto;
import social.benji.benji_backend_api.consultation.service.ExpertProfileService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/expert-profiles")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Expert Profiles", description = "Creates and queries expert profiles by verification status and specialty, exposes active experts, and supports profile and administrator-field updates.")
public class ExpertProfileController {

    private final ExpertProfileService expertProfileService;

    @Operation(summary = "Create an expert profile")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ExpertProfileDto> create(@Valid @RequestBody ExpertProfileDto expertProfileDto) {
        log.info("Creating expert profile");
        return ResponseEntity.status(HttpStatus.CREATED).body(expertProfileService.create(expertProfileDto));
    }

    @Operation(summary = "Get an expert profile by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ExpertProfileDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching expert profile with id: {}", id);
        return ResponseEntity.ok(expertProfileService.findById(id));
    }

    @Operation(summary = "List expert profiles")
    @ApiResponse(responseCode = "200", description = "لیست پروفایل‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ExpertProfileDto>> findAll() {
        return ResponseEntity.ok(expertProfileService.findAll());
    }

    @Operation(summary = "Get the current expert’s profile")

    @GetMapping("/me")
    public ResponseEntity<ExpertProfileDto> findMine() {
        return ResponseEntity.ok(expertProfileService.findMine());
    }

    @Operation(summary = "List expert profiles by verification status")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان با موفقیت دریافت شد")
    @GetMapping("/status/{verificationStatus}")
    public ResponseEntity<List<ExpertProfileDto>> findByVerificationStatus(@Parameter(description = "شناسه مورد") @PathVariable ExpertVerificationStatus verificationStatus) {
        return ResponseEntity.ok(expertProfileService.findByVerificationStatus(verificationStatus));
    }

    @Operation(summary = "List active expert profiles")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان فعال با موفقیت دریافت شد")
    @GetMapping("/active")
    public ResponseEntity<List<ExpertProfileDto>> findAllActive() {
        return ResponseEntity.ok(expertProfileService.findAllActive());
    }

    @Operation(summary = "List expert profiles by specialty")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان با موفقیت دریافت شد")
    @GetMapping("/specialty/{specialty}")
    public ResponseEntity<List<ExpertProfileDto>> findBySpecialty(@Parameter(description = "شناسه مورد") @PathVariable String specialty) {
        return ResponseEntity.ok(expertProfileService.findBySpecialty(specialty));
    }

    @Operation(summary = "Update an expert profile")

    @PutMapping("/{id}")
    public ResponseEntity<ExpertProfileDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ExpertProfileDto expertProfileDto) {
        log.info("Updating expert profile with id: {}", id);
        expertProfileDto.setId(id);
        return ResponseEntity.ok(expertProfileService.update(expertProfileDto));
    }

    @Operation(summary = "Update an expert’s verification status or active state")

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/admin")
    public ResponseEntity<ExpertProfileDto> updateAdminFields(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Parameter(description = "پارامتر verificationStatus") @RequestParam(required = false) ExpertVerificationStatus verificationStatus,
            @Parameter(description = "پارامتر param") @RequestParam(required = false) Boolean active) {
        log.info("Updating admin expert profile fields with id: {}", id);
        return ResponseEntity.ok(expertProfileService.updateAdminFields(id, verificationStatus, active));
    }

    @Operation(summary = "Delete an expert profile")

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting expert profile with id: {}", id);
        expertProfileService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

