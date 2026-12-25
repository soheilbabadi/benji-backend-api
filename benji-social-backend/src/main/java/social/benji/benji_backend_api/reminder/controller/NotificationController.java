package social.benji.benji_backend_api.reminder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.reminder.controller.dto.NotificationResponse;
import social.benji.benji_backend_api.reminder.service.NotificationService;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Notifications", description = "Lists the authenticated user’s unread or paginated notifications and marks an owned notification as read.")
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "List unread notifications for the current user")

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> listUnread(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(notificationService.listUnread(
                requireUserId(principal)));
    }

    @Operation(summary = "List the current user’s notifications")

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/all")
    public ResponseEntity<Page<NotificationResponse>> listAll(
            @Parameter(description = "page parameter") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "size parameter") @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(notificationService.listAll(
                requireUserId(principal),
                PageRequest.of(page, size)));
    }

    @Operation(summary = "Mark an owned notification as read")

    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markRead(
            @Parameter(description = "resource identifier") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(notificationService.markRead(
                id,
                requireUserId(principal)));
    }

    private UUID requireUserId(UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new BenjiCustomException.ResourceUnauthorizedException(
                    "Authentication is required");
        }
        return principal.id();
    }
}
