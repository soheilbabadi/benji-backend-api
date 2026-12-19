package social.benji.benji_backend_api.lostfound.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.lostfound.domain.ReportStatus;
import social.benji.benji_backend_api.lostfound.repository.AdvertisementReportRepository;
import social.benji.benji_backend_api.lostfound.service.LostFoundAdvertisementService;
import social.benji.benji_backend_api.lostfound.web.dto.LostFoundDtos.*;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Minimal MVP moderation console for admins (ROLE_ADMIN enforced by SecurityConfig). */
@Tag(name = "Controller", description = "Controller API endpoints")
@RestController
@RequestMapping("/api/admin/lost-found")
@PreAuthorize("hasRole('ADMIN')")
class LostFoundAdminController {

    private final LostFoundAdvertisementService service;
    private final AdvertisementReportRepository reports;
    private final LostFoundMapper mapper;

    LostFoundAdminController(LostFoundAdvertisementService service,
                             AdvertisementReportRepository reports,
                             LostFoundMapper mapper) {
        this.service = service;
        this.reports = reports;
        this.mapper = mapper;
    }

    @Operation(summary = "Open reports", description = "Executes the openReports endpoint.")

    @GetMapping("/reports")
    public Page<social.benji.benji_backend_api.lostfound.domain.AdvertisementReportEntity> openReports(
            @PageableDefault(size = 50) Pageable pageable) {
        return reports.findByStatusOrderByCreatedAtAsc(ReportStatus.OPEN, pageable);
    }

    @Operation(summary = "Approve", description = "Executes the approve endpoint.")

    @PostMapping("/ads/{publicId}/approve")
    public ManagedAdvertisementDto approve(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                           @AuthenticationPrincipal UserPrincipal admin) {
        return mapper.toManaged(service.approve(admin.id(), publicId));
    }

    @Operation(summary = "Reject", description = "Executes the reject endpoint.")

    @PostMapping("/ads/{publicId}/reject")
    public ManagedAdvertisementDto reject(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                         @Valid @RequestBody RejectAdvertisementRequest body,
                                         @AuthenticationPrincipal UserPrincipal admin) {
        return mapper.toManaged(service.reject(admin.id(), publicId, body.reason()));
    }

    @Operation(summary = "Deactivate", description = "Executes the deactivate endpoint.")

    @PostMapping("/ads/{publicId}/deactivate")
    public ManagedAdvertisementDto deactivate(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                              @Valid @RequestBody DeactivateAdvertisementRequest body,
                                              @AuthenticationPrincipal UserPrincipal admin) {
        return mapper.toManaged(service.hideByAdmin(admin.id(), publicId, body.reason()));
    }

    @Operation(summary = "Delete expired or deactivated", description = "Executes the deleteExpiredOrDeactivated endpoint.")

    @DeleteMapping("/ads/{publicId}")
    public void deleteExpiredOrDeactivated(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                           @AuthenticationPrincipal UserPrincipal admin) {
        service.deleteExpiredOrDeactivatedByAdmin(admin.id(), publicId);
    }

    @Operation(summary = "Review", description = "Executes the review endpoint.")

    @PostMapping("/reports/{reportId}/review")
    public void review(@Parameter(description = "report identifier") @PathVariable UUID reportId,
                       @Valid @RequestBody ReviewReportRequest body,
                       @AuthenticationPrincipal UserPrincipal admin) {
        service.reviewReport(admin.id(), reportId, body.outcome(), body.note());
    }
}
