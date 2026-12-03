package social.benji.benji_backend_api.weight.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import social.benji.benji_backend_api.weight.api.dto.CreateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.UpdateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.api.dto.WeightMeasurementResponse;
import social.benji.benji_backend_api.weight.api.dto.WeightChartResponse;
import social.benji.benji_backend_api.weight.application.WeightMeasurementService;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Tag(name = "Weight Measurements", description = "Pet weight measurement CRUD APIs")
@RestController
@RequestMapping("/api/v1/pets/{petId}/weight-measurements")
@RequiredArgsConstructor
public class WeightMeasurementController {

    private final WeightMeasurementService weightMeasurementService;

    @Operation(
            summary = "Create a weight measurement",
            description = "Creates a measurement for an owned pet and updates the pet weight snapshot.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Weight measurement created"),
            @ApiResponse(responseCode = "400", description = "Invalid measurement data"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "409", description = "Measurement already exists at timestamp")
    })
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<WeightMeasurementResponse> create(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Valid @RequestBody CreateWeightMeasurementRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                weightMeasurementService.create(petId, request, requireCallerId(principal)));
    }

    @Operation(
            summary = "Get weight chart",
            description = "Aggregates owned-pet weight measurements by daily, weekly, or monthly buckets.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Weight chart returned"),
            @ApiResponse(responseCode = "400", description = "Invalid period or date range"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/chart")
    public ResponseEntity<WeightChartResponse> getChart(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Chart period")
            @RequestParam(defaultValue = "DAILY") ChartPeriod period,
            @Parameter(description = "Range start")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "Range end")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(weightMeasurementService.getChart(
                petId,
                requireCallerId(principal),
                period,
                from,
                to));
    }

    @Operation(
            summary = "List weight measurements",
            description = "Lists measurements for an owned pet in descending measurement-time order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Measurements returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<Page<WeightMeasurementResponse>> list(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(weightMeasurementService.list(
                petId,
                requireCallerId(principal),
                PageRequest.of(page, size)));
    }

    @Operation(
            summary = "Get a weight measurement",
            description = "Returns a measurement only when it belongs to the owned pet.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Measurement returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Measurement belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or measurement not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<WeightMeasurementResponse> getById(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Weight measurement identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(weightMeasurementService.getById(
                petId,
                id,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "List measurements in a date range",
            description = "Lists measurements in ascending time order within an inclusive UTC range.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Measurements returned"),
            @ApiResponse(responseCode = "400", description = "Invalid range"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/range")
    public ResponseEntity<List<WeightMeasurementResponse>> listByDateRange(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Range start")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @Parameter(description = "Range end")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(weightMeasurementService.listByDateRange(
                petId,
                requireCallerId(principal),
                from,
                to));
    }

    @Operation(
            summary = "Update a weight measurement",
            description = "Updates measurement fields and refreshes the pet weight snapshot if it is latest.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Measurement updated"),
            @ApiResponse(responseCode = "400", description = "Invalid measurement data"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Measurement belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or measurement not found"),
            @ApiResponse(responseCode = "409", description = "Measurement timestamp conflicts")
    })
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}")
    public ResponseEntity<WeightMeasurementResponse> update(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Weight measurement identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateWeightMeasurementRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(weightMeasurementService.update(
                petId,
                id,
                request,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "Delete a weight measurement",
            description = "Hard-deletes a measurement and recomputes the pet snapshot when deleting the latest.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Measurement deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Measurement belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or measurement not found")
    })
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Weight measurement identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        weightMeasurementService.delete(petId, id, requireCallerId(principal));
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
