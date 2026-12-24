package social.benji.benji_backend_api.checkin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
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
import social.benji.benji_backend_api.checkin.controller.dto.CreateSymptomRequest;
import social.benji.benji_backend_api.checkin.controller.dto.SymptomResponse;
import social.benji.benji_backend_api.checkin.controller.dto.SymptomTrendResponse;
import social.benji.benji_backend_api.checkin.controller.dto.UpdateSymptomRequest;
import social.benji.benji_backend_api.checkin.service.SymptomService;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Tag(name = "Symptoms", description = "Pet symptom CRUD and trend APIs")
@RestController
@RequestMapping("/api/v1/pets/{petId}/symptoms")
@RequiredArgsConstructor
public class SymptomController {

    private final SymptomService symptomService;

    @Operation(
            summary = "Create a symptom",
            description = "Creates a symptom for an owned pet and optionally links it to an owned check-in.")
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<SymptomResponse> create(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Valid @RequestBody CreateSymptomRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                symptomService.create(petId, request, requireCallerId(principal)));
    }

    @Operation(
            summary = "Get a symptom",
            description = "Returns a symptom only when it belongs to the owned pet.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<SymptomResponse> getById(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Symptom identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.getById(
                petId,
                id,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "List symptoms",
            description = "Lists owned-pet symptoms in descending recorded-time order, optionally filtered by type.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<Page<SymptomResponse>> list(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Optional symptom type")
            @RequestParam(required = false) SymptomType type,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.list(
                petId,
                requireCallerId(principal),
                type,
                PageRequest.of(page, size)));
    }

    @Operation(
            summary = "List symptoms in a date range",
            description = "Lists symptoms in ascending recorded-time order within the requested range.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/range")
    public ResponseEntity<List<SymptomResponse>> listByDateRange(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Range start")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "Range end")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.listByDateRange(
                petId,
                requireCallerId(principal),
                from,
                to));
    }

    @Operation(
            summary = "List symptoms by check-in",
            description = "Lists symptoms linked to an owned check-in for the same pet.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/by-check-in/{checkInId}")
    public ResponseEntity<List<SymptomResponse>> listByCheckIn(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Daily check-in identifier") @PathVariable UUID checkInId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.listByCheckIn(
                petId,
                checkInId,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "Update a symptom",
            description = "Partially updates symptom fields and optionally changes or adds its check-in link.")
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}")
    public ResponseEntity<SymptomResponse> update(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Symptom identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateSymptomRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.update(
                petId,
                id,
                request,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "Delete a symptom",
            description = "Hard-deletes a symptom for an owned pet.")
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Symptom identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        symptomService.delete(petId, id, requireCallerId(principal));
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get symptom trend",
            description = "Aggregates symptom occurrences by type and daily, weekly, or monthly buckets.")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/trend")
    public ResponseEntity<SymptomTrendResponse> getTrend(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Range start")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "Range end")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @Parameter(description = "Trend period")
            @RequestParam(defaultValue = "DAILY") ChartPeriod period,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(symptomService.getTrend(
                petId,
                requireCallerId(principal),
                from,
                to,
                period));
    }

    private UUID requireCallerId(UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new BenjiCustomException.ResourceUnauthorizedException(
                    "Authentication is required");
        }
        return principal.id();
    }
}
