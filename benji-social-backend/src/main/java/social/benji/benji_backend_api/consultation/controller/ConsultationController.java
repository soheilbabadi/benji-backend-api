package social.benji.benji_backend_api.consultation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.AppendConsultationToPetLifeRecordRequest;
import social.benji.benji_backend_api.consultation.dto.ConsultationDto;
import social.benji.benji_backend_api.consultation.service.ConsultationService;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "مشاوره‌ها", description = "مدیریت مشاوره‌های پزشکی")
public class ConsultationController {

    private final ConsultationService consultationService;

    @Operation(summary = "ایجاد مشاوره جدید")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "مشاوره با موفقیت ایجاد شد"),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است")
    })




    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationDto> create(@Valid @RequestBody ConsultationDto consultationDto) {
        log.info("Creating consultation");
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.create(consultationDto));
    }

    @Operation(summary = "دریافت مشاوره بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "مشاوره با موفقیت دریافت شد"),
            @ApiResponse(responseCode = "404", description = "مشاوره یافت نشد")
    })




    @GetMapping("/{id}")
    public ResponseEntity<ConsultationDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching consultation with id: {}", id);
        return ResponseEntity.ok(consultationService.findById(id));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت تمام مشاوره‌ها")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationDto>> findAll() {
        return ResponseEntity.ok(consultationService.findAll());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت مشاوره‌های من به‌عنوان صاحب حیوان")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/owner/me")
    public ResponseEntity<List<ConsultationDto>> findMyOwnerConsultations() {
        return ResponseEntity.ok(consultationService.findMyOwnerConsultations());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت مشاوره‌های من به‌عنوان متخصص")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/expert/me")
    public ResponseEntity<List<ConsultationDto>> findMyAssignedExpertConsultations() {
        return ResponseEntity.ok(consultationService.findMyAssignedExpertConsultations());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت مشاوره‌ها بر اساس وضعیت")
    @ApiResponse(responseCode = "200", description = "لیست مشاوره‌ها با موفقیت دریافت شد")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ConsultationDto>> findByStatus(@Parameter(description = "شناسه مورد") @PathVariable ConsultationStatus status) {
        return ResponseEntity.ok(consultationService.findByStatus(status));
    }

    @Operation(summary = "افزودن نتیجه مشاوره به پرونده سلامت حیوان")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "نتیجه مشاوره با موفقیت به پرونده سلامت اضافه شد"),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است"),
            @ApiResponse(responseCode = "403", description = "فقط صاحب مشاوره مجاز است"),
            @ApiResponse(responseCode = "404", description = "مشاوره یافت نشد")
    })




    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{publicId}/append-to-pet-life-record")
    public ResponseEntity<EntryResponse> appendToPetLifeRecord(
            @Parameter(description = "شناسه public") @PathVariable String publicId,
            @Valid @RequestBody AppendConsultationToPetLifeRecordRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new social.benji.benji_backend_api.exception.BenjiCustomException.ResourceUnauthorizedException(
                    "Authentication is required");
        }
        log.info("Appending consultation {} answer to pet life record", publicId);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                consultationService.appendToPetLifeRecord(publicId, request, principal.id().toString()));
    }

    @Operation(summary = "به‌روزرسانی مشاوره")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "مشاوره با موفقیت به‌روزرسانی شد"),
            @ApiResponse(responseCode = "404", description = "مشاوره یافت نشد")
    })




    @PreAuthorize("hasRole(\'ADMIN\')")
    @PutMapping("/{id}")
    public ResponseEntity<ConsultationDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationDto consultationDto) {
        log.info("Updating consultation with id: {}", id);
        consultationDto.setId(id);
        return ResponseEntity.ok(consultationService.update(consultationDto));
    }

    @Operation(summary = "حذف مشاوره بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "مشاوره با موفقیت حذف شد"),
            @ApiResponse(responseCode = "404", description = "مشاوره یافت نشد")
    })




    @PreAuthorize("hasRole(\'ADMIN\')")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting consultation with id: {}", id);
        consultationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

