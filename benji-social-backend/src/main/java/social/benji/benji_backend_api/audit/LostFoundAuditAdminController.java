package social.benji.benji_backend_api.audit;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Lost & Found Audit", description = "Provides administrator-only audit history for a lost & found advertisement, including its recorded revisions.")
@RestController
@RequestMapping("/api/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
class LostFoundAuditAdminController {
    private final LostFoundAuditService auditService;

    LostFoundAuditAdminController(LostFoundAuditService auditService) {
        this.auditService = auditService;
    }

    @Operation(summary = "List audit revisions for a lost & found advertisement")

    @GetMapping("/lost-found/{publicId}")
    public List<LostFoundAuditService.AuditRevisionDto> lostFoundHistory(
            @Parameter(description = "resource identifier") @PathVariable UUID publicId) {
        return auditService.revisionsForPublicAdvertisement(publicId);
    }
}
