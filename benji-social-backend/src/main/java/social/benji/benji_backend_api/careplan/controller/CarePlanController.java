package social.benji.benji_backend_api.careplan.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.careplan.controller.dto.CarePlanTemplateResponse;
import social.benji.benji_backend_api.careplan.controller.dto.CreateCarePlanRequest;
import social.benji.benji_backend_api.careplan.controller.dto.PetCarePlanResponse;
import social.benji.benji_backend_api.careplan.controller.dto.UpdateCarePlanRequest;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;
import social.benji.benji_backend_api.careplan.service.CarePlanService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;

@Tag(name = "Care Plans", description = "Exposes care-plan template administration and authenticated pet-owner operations to activate, view, and deactivate a pet care plan.")
@RestController
@RequestMapping
@RequiredArgsConstructor
public class CarePlanController {

    private final CarePlanService carePlanService;

    @Operation(summary = "Create a care-plan template")

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/v1/care-plans")
    public ResponseEntity<CarePlanTemplateResponse> create(
            @Valid @RequestBody CreateCarePlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carePlanService.createTemplate(request));
    }

    @Operation(summary = "Update a care-plan template")

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<CarePlanTemplateResponse> update(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateCarePlanRequest request) {
        return ResponseEntity.ok(carePlanService.updateTemplate(id, request));
    }

    @Operation(summary = "Get a care-plan template by ID")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<CarePlanTemplateResponse> get(@Parameter(description = "resource identifier") @PathVariable UUID id) {
        return ResponseEntity.ok(carePlanService.getTemplate(id));
    }

    @Operation(summary = "List active care-plan templates")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/care-plans")
    public ResponseEntity<List<CarePlanTemplateResponse>> list(
            @Parameter(description = "species parameter") @RequestParam(required = false) PetSpecies species,
            @Parameter(description = "param parameter") @RequestParam(required = false) AgeGroup ageGroup) {
        return ResponseEntity.ok(carePlanService.listActiveTemplates(species, ageGroup));
    }

    @Operation(summary = "Delete a care-plan template")

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "resource identifier") @PathVariable UUID id) {
        carePlanService.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate a care plan for a pet")

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/api/v1/pets/{petId}/care-plans/{carePlanId}/activate")
    public ResponseEntity<PetCarePlanResponse> activate(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "care plan identifier") @PathVariable UUID carePlanId,
            @AuthenticationPrincipal UserPrincipal principal) {
        PetCarePlanResponse response = carePlanService.activateCarePlan(
                petId,
                carePlanId,
                requireCallerId(principal));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List care plans for a pet")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/pets/{petId}/care-plans")
    public ResponseEntity<List<PetCarePlanResponse>> listPetCarePlans(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(carePlanService.listPetCarePlans(
                petId,
                requireCallerId(principal)));
    }

    @Operation(summary = "Get an activated pet care plan")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/pet-care-plans/{id}")
    public ResponseEntity<PetCarePlanResponse> getPetCarePlan(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(carePlanService.getPetCarePlan(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Deactivate a pet care plan")

    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/api/v1/pet-care-plans/{id}")
    public ResponseEntity<Void> deactivate(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        carePlanService.deactivateCarePlan(id, requireCallerId(principal));
        return ResponseEntity.noContent().build();
    }

    private UUID requireCallerId(UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new BenjiCustomException.ResourceUnauthorizedException(
                    "Authentication is required");
        }
        return principal.id();
    }
}
