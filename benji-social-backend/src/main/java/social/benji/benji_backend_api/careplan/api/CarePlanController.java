package social.benji.benji_backend_api.careplan.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import social.benji.benji_backend_api.careplan.api.dto.CarePlanTemplateResponse;
import social.benji.benji_backend_api.careplan.api.dto.CreateCarePlanRequest;
import social.benji.benji_backend_api.careplan.api.dto.PetCarePlanResponse;
import social.benji.benji_backend_api.careplan.api.dto.UpdateCarePlanRequest;
import social.benji.benji_backend_api.careplan.application.CarePlanService;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "CarePlan", description = "CarePlan API endpoints")
@RestController
@RequestMapping
@RequiredArgsConstructor
public class CarePlanController {

    private final CarePlanService carePlanService;

    @Operation(summary = "Create", description = "Executes the create endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/v1/care-plans")
    public ResponseEntity<CarePlanTemplateResponse> create(
            @Valid @RequestBody CreateCarePlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carePlanService.createTemplate(request));
    }

    @Operation(summary = "Update", description = "Executes the update endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<CarePlanTemplateResponse> update(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateCarePlanRequest request) {
        return ResponseEntity.ok(carePlanService.updateTemplate(id, request));
    }

    @Operation(summary = "Get", description = "Executes the get endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<CarePlanTemplateResponse> get(@Parameter(description = "resource identifier") @PathVariable UUID id) {
        return ResponseEntity.ok(carePlanService.getTemplate(id));
    }

    @Operation(summary = "List", description = "Executes the list endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/care-plans")
    public ResponseEntity<List<CarePlanTemplateResponse>> list(
            @Parameter(description = "species parameter") @RequestParam(required = false) PetSpecies species,
            @Parameter(description = "param parameter") @RequestParam(required = false) AgeGroup ageGroup) {
        return ResponseEntity.ok(carePlanService.listActiveTemplates(species, ageGroup));
    }

    @Operation(summary = "Delete", description = "Executes the delete endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/v1/care-plans/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "resource identifier") @PathVariable UUID id) {
        carePlanService.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Activate", description = "Executes the activate endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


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

    @Operation(summary = "List pet care plans", description = "Executes the listPetCarePlans endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/pets/{petId}/care-plans")
    public ResponseEntity<List<PetCarePlanResponse>> listPetCarePlans(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(carePlanService.listPetCarePlans(
                petId,
                requireCallerId(principal)));
    }

    @Operation(summary = "Get pet care plan", description = "Executes the getPetCarePlan endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/api/v1/pet-care-plans/{id}")
    public ResponseEntity<PetCarePlanResponse> getPetCarePlan(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(carePlanService.getPetCarePlan(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Deactivate", description = "Executes the deactivate endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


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
