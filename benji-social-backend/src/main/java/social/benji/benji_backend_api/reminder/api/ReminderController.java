package social.benji.benji_backend_api.reminder.api;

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
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.reminder.api.dto.CreateReminderRequest;
import social.benji.benji_backend_api.reminder.api.dto.ReminderResponse;
import social.benji.benji_backend_api.reminder.api.dto.UpdateReminderRequest;
import social.benji.benji_backend_api.reminder.application.ReminderService;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Reminder", description = "Reminder API endpoints")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @Operation(summary = "List by owner", description = "Executes the listByOwner endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/reminders")
    public ResponseEntity<List<ReminderResponse>> listByOwner(
            @Parameter(description = "status parameter") @RequestParam(required = false) ReminderStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.listByOwner(
                requireCallerId(principal),
                status));
    }

    @Operation(summary = "Create", description = "Executes the create endpoint.")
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
    @PostMapping("/pets/{petId}/reminders")
    public ResponseEntity<ReminderResponse> create(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Valid @RequestBody CreateReminderRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ReminderResponse response = reminderService.create(
                petId,
                request,
                requireCallerId(principal));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List by pet", description = "Executes the listByPet endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/pets/{petId}/reminders")
    public ResponseEntity<List<ReminderResponse>> listByPet(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "status parameter") @RequestParam(required = false) ReminderStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.listByPet(
                petId,
                requireCallerId(principal),
                status));
    }

    @Operation(summary = "Get by id", description = "Executes the getById endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/reminders/{id}")
    public ResponseEntity<ReminderResponse> getById(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.getById(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Update", description = "Executes the update endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/reminders/{id}")
    public ResponseEntity<ReminderResponse> update(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @Valid @RequestBody UpdateReminderRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.update(
                id,
                request,
                requireCallerId(principal)));
    }

    @Operation(summary = "Complete", description = "Executes the complete endpoint.")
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
    @PostMapping("/reminders/{id}/complete")
    public ResponseEntity<ReminderResponse> complete(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.complete(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Pause", description = "Executes the pause endpoint.")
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
    @PostMapping("/reminders/{id}/pause")
    public ResponseEntity<ReminderResponse> pause(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.pause(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Resume", description = "Executes the resume endpoint.")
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
    @PostMapping("/reminders/{id}/resume")
    public ResponseEntity<ReminderResponse> resume(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.resume(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Cancel", description = "Executes the cancel endpoint.")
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
    @DeleteMapping("/reminders/{id}")
    public ResponseEntity<Void> cancel(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        reminderService.cancel(id, requireCallerId(principal));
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
