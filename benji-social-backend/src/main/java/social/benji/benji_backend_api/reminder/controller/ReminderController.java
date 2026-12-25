package social.benji.benji_backend_api.reminder.controller;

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
import social.benji.benji_backend_api.reminder.controller.dto.CreateReminderRequest;
import social.benji.benji_backend_api.reminder.controller.dto.ReminderResponse;
import social.benji.benji_backend_api.reminder.controller.dto.UpdateReminderRequest;
import social.benji.benji_backend_api.reminder.service.ReminderService;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Pet Reminders", description = "Creates and retrieves owner-scoped pet reminders, updates reminder details, changes reminder status, and cancels reminders.")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @Operation(summary = "List the current owner’s reminders by status")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/reminders")
    public ResponseEntity<List<ReminderResponse>> listByOwner(
            @Parameter(description = "status parameter") @RequestParam(required = false) ReminderStatus status,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.listByOwner(
                requireCallerId(principal),
                status));
    }

    @Operation(summary = "Create a reminder for a pet")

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

    @Operation(summary = "List a pet’s reminders by status")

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

    @Operation(summary = "Get an owned reminder by ID")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/reminders/{id}")
    public ResponseEntity<ReminderResponse> getById(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.getById(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Update an owned reminder")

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

    @Operation(summary = "Mark an owned reminder complete")

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/reminders/{id}/complete")
    public ResponseEntity<ReminderResponse> complete(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.complete(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Pause an owned reminder")

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/reminders/{id}/pause")
    public ResponseEntity<ReminderResponse> pause(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.pause(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Resume an owned reminder")

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/reminders/{id}/resume")
    public ResponseEntity<ReminderResponse> resume(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reminderService.resume(
                id,
                requireCallerId(principal)));
    }

    @Operation(summary = "Cancel an owned reminder")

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
