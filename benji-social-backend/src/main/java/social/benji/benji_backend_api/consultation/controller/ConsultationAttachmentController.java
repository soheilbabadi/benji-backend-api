package social.benji.benji_backend_api.consultation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDto;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDownloadDto;
import social.benji.benji_backend_api.consultation.service.ConsultationAttachmentService;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultation-attachments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "پیوست‌های مشاوره", description = "مدیریت فایل‌های پیوست شده به مشاوره")
public class ConsultationAttachmentController {

    private final ConsultationAttachmentService consultationAttachmentService;

    @Operation(summary = "ایجاد پیوست جدید")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "پیوست با موفقیت ایجاد شد"),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است")
    })




    @PreAuthorize("isAuthenticated()")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ConsultationAttachmentDto> upload(@Parameter(description = "شناسه consultation") @RequestParam String consultationId,
                                                            @RequestPart("file") MultipartFile file,
                                                            @Parameter(description = "پارامتر description") @RequestParam(required = false) String description,
                                                            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null || principal.id() == null) {
            throw new BenjiCustomException.ResourceUnauthorizedException("Authentication is required");
        }
        log.info("Uploading consultation attachment for consultationPublicId={}", consultationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(consultationAttachmentService.upload(
                        consultationId,
                        file,
                        principal.id().toString()));
    }

    @Operation(summary = "ایجاد لینک دانلود کوتاه‌مدت برای پیوست")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "لینک با موفقیت ایجاد شد"),
            @ApiResponse(responseCode = "404", description = "پیوست یافت نشد")
    })




    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}/download")
    public ResponseEntity<ConsultationAttachmentDownloadDto> download(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        return ResponseEntity.ok(consultationAttachmentService.download(id));
    }

    @Operation(summary = "دریافت پیوست بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "پیوست با موفقیت دریافت شد"),
            @ApiResponse(responseCode = "404", description = "پیوست یافت نشد")
    })




    @GetMapping("/{id}")
    public ResponseEntity<ConsultationAttachmentDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching attachment with id: {}", id);
        return ResponseEntity.ok(consultationAttachmentService.findById(id));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت تمام پیوست‌ها")
    @ApiResponse(responseCode = "200", description = "لیست پیوست‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationAttachmentDto>> findAll() {
        return ResponseEntity.ok(consultationAttachmentService.findAll());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت پیوست‌ها بر اساس شناسه مشاوره")
    @ApiResponse(responseCode = "200", description = "لیست پیوست‌ها با موفقیت دریافت شد")
    @GetMapping("/consultation/{consultationId}")
    public ResponseEntity<List<ConsultationAttachmentDto>> findByConsultationId(@Parameter(description = "شناسه مورد") @PathVariable String consultationId) {
        return ResponseEntity.ok(consultationAttachmentService.findByConsultationId(consultationId));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت پیوست‌های آپلودشده توسط من")
    @ApiResponse(responseCode = "200", description = "لیست پیوست‌ها با موفقیت دریافت شد")
    @GetMapping("/me")
    public ResponseEntity<List<ConsultationAttachmentDto>> findMyUploads() {
        return ResponseEntity.ok(consultationAttachmentService.findMyUploads());
    }

    @Operation(summary = "به‌روزرسانی پیوست")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "پیوست با موفقیت به‌روزرسانی شد"),
            @ApiResponse(responseCode = "404", description = "پیوست یافت نشد")
    })
    // Authorization is enforced in ConsultationAttachmentServiceImpl (uploader or admin).




    @PutMapping("/{id}")
    public ResponseEntity<ConsultationAttachmentDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @RequestBody ConsultationAttachmentDto attachmentDto) {
        log.info("Updating attachment with id: {}", id);
        attachmentDto.setId(id);
        return ResponseEntity.ok(consultationAttachmentService.update(attachmentDto));
    }

    @Operation(summary = "حذف پیوست بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "پیوست با موفقیت حذف شد"),
            @ApiResponse(responseCode = "404", description = "پیوست یافت نشد")
    })
    // Authorization is enforced in ConsultationAttachmentServiceImpl (uploader or admin).




    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting attachment with id: {}", id);
        consultationAttachmentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
