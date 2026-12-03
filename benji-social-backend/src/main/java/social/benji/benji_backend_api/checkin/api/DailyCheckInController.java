package social.benji.benji_backend_api.checkin.api;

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
import social.benji.benji_backend_api.checkin.api.dto.CreateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.api.dto.DailyCheckInResponse;
import social.benji.benji_backend_api.checkin.api.dto.UpdateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.application.DailyCheckInService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Daily Check-ins", description = "Daily pet health check-in CRUD APIs")
@RestController
@RequestMapping("/api/v1/pets/{petId}/check-ins")
@RequiredArgsConstructor
public class DailyCheckInController {

    private final DailyCheckInService dailyCheckInService;

    @Operation(
            summary = "Create today's check-in",
            description = "Creates one daily check-in for an owned pet using today's UTC date.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Daily check-in created"),
            @ApiResponse(responseCode = "400", description = "Invalid check-in data"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found"),
            @ApiResponse(responseCode = "409", description = "Today's check-in already exists")
    })
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<DailyCheckInResponse> create(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Valid @RequestBody CreateDailyCheckInRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                dailyCheckInService.createToday(petId, request, requireCallerId(principal)));
    }

    @Operation(
            summary = "Get today's check-in",
            description = "Returns the owned pet's check-in for today's UTC date.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily check-in returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet or today's check-in not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/today")
    public ResponseEntity<DailyCheckInResponse> getToday(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dailyCheckInService.getToday(
                petId,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "Get check-in by ID",
            description = "Returns a check-in only when it belongs to the owned pet.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily check-in returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Check-in belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or check-in not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<DailyCheckInResponse> getById(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Daily check-in identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dailyCheckInService.getById(
                petId,
                id,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "List daily check-ins",
            description = "Lists check-ins for an owned pet in descending check-in-date order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Check-ins returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<Page<DailyCheckInResponse>> list(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dailyCheckInService.list(
                petId,
                requireCallerId(principal),
                PageRequest.of(page, size)));
    }

    @Operation(
            summary = "List check-ins in a date range",
            description = "Lists check-ins in descending date order within the inclusive date range.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Check-ins returned"),
            @ApiResponse(responseCode = "400", description = "Invalid date range"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Pet not owned by caller"),
            @ApiResponse(responseCode = "404", description = "Pet not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/range")
    public ResponseEntity<List<DailyCheckInResponse>> listByDateRange(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Range start")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Range end")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dailyCheckInService.listByDateRange(
                petId,
                requireCallerId(principal),
                from,
                to));
    }

    @Operation(
            summary = "Update a daily check-in",
            description = "Updates supplied check-in fields and clears notes when an empty value is submitted.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily check-in updated"),
            @ApiResponse(responseCode = "400", description = "Invalid check-in data"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Check-in belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or check-in not found")
    })
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}")
    public ResponseEntity<DailyCheckInResponse> update(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Daily check-in identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateDailyCheckInRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(dailyCheckInService.update(
                petId,
                id,
                request,
                requireCallerId(principal)));
    }

    @Operation(
            summary = "Delete a daily check-in",
            description = "Hard-deletes a check-in without deleting symptoms that reference it loosely.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Daily check-in deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Check-in belongs to another pet"),
            @ApiResponse(responseCode = "404", description = "Pet or check-in not found")
    })
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Pet identifier") @PathVariable UUID petId,
            @Parameter(description = "Daily check-in identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        dailyCheckInService.delete(petId, id, requireCallerId(principal));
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
