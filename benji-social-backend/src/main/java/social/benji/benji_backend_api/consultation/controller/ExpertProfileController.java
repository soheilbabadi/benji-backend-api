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
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus;
import social.benji.benji_backend_api.consultation.dto.ExpertProfileDto;
import social.benji.benji_backend_api.consultation.service.ExpertProfileService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/expert-profiles")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "پروفایل متخصصان", description = "مدیریت پروفایل متخصصان تأییدشده")
public class ExpertProfileController {

    private final ExpertProfileService expertProfileService;

    @Operation(summary = "ایجاد پروفایل متخصص جدید")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "پروفایل با موفقیت ایجاد شد"),
            @ApiResponse(responseCode = "400", description = "اطلاعات ورودی نامعتبر است")
    })




    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ExpertProfileDto> create(@Valid @RequestBody ExpertProfileDto expertProfileDto) {
        log.info("Creating expert profile");
        return ResponseEntity.status(HttpStatus.CREATED).body(expertProfileService.create(expertProfileDto));
    }

    @Operation(summary = "دریافت پروفایل متخصص بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "پروفایل با موفقیت دریافت شد"),
            @ApiResponse(responseCode = "404", description = "پروفایل یافت نشد")
    })




    @GetMapping("/{id}")
    public ResponseEntity<ExpertProfileDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching expert profile with id: {}", id);
        return ResponseEntity.ok(expertProfileService.findById(id));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت تمام پروفایل‌های متخصصان")
    @ApiResponse(responseCode = "200", description = "لیست پروفایل‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ExpertProfileDto>> findAll() {
        return ResponseEntity.ok(expertProfileService.findAll());
    }

    @Operation(summary = "دریافت پروفایل متخصص من")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "پروفایل با موفقیت دریافت شد"),
            @ApiResponse(responseCode = "404", description = "پروفایل یافت نشد")
    })




    @GetMapping("/me")
    public ResponseEntity<ExpertProfileDto> findMine() {
        return ResponseEntity.ok(expertProfileService.findMine());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت متخصصان بر اساس وضعیت تأیید")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان با موفقیت دریافت شد")
    @GetMapping("/status/{verificationStatus}")
    public ResponseEntity<List<ExpertProfileDto>> findByVerificationStatus(@Parameter(description = "شناسه مورد") @PathVariable ExpertVerificationStatus verificationStatus) {
        return ResponseEntity.ok(expertProfileService.findByVerificationStatus(verificationStatus));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت تمام متخصصان فعال")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان فعال با موفقیت دریافت شد")
    @GetMapping("/active")
    public ResponseEntity<List<ExpertProfileDto>> findAllActive() {
        return ResponseEntity.ok(expertProfileService.findAllActive());
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "عملیات با موفقیت انجام شد"),
            @ApiResponse(responseCode = "400", description = "پارامترهای درخواست نامعتبر است"),
            @ApiResponse(responseCode = "404", description = "منبع موردنظر یافت نشد")
    })

    @Operation(summary = "دریافت متخصصان بر اساس تخصص")
    @ApiResponse(responseCode = "200", description = "لیست متخصصان با موفقیت دریافت شد")
    @GetMapping("/specialty/{specialty}")
    public ResponseEntity<List<ExpertProfileDto>> findBySpecialty(@Parameter(description = "شناسه مورد") @PathVariable String specialty) {
        return ResponseEntity.ok(expertProfileService.findBySpecialty(specialty));
    }

    @Operation(summary = "به‌روزرسانی پروفایل متخصص")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "پروفایل با موفقیت به‌روزرسانی شد"),
            @ApiResponse(responseCode = "404", description = "پروفایل یافت نشد")
    })




    @PutMapping("/{id}")
    public ResponseEntity<ExpertProfileDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ExpertProfileDto expertProfileDto) {
        log.info("Updating expert profile with id: {}", id);
        expertProfileDto.setId(id);
        return ResponseEntity.ok(expertProfileService.update(expertProfileDto));
    }

    @Operation(summary = "به‌روزرسانی فیلدهای مدیریتی پروفایل متخصص")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "فیلدهای مدیریتی با موفقیت به‌روزرسانی شد"),
            @ApiResponse(responseCode = "404", description = "پروفایل یافت نشد")
    })




    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/admin")
    public ResponseEntity<ExpertProfileDto> updateAdminFields(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Parameter(description = "پارامتر verificationStatus") @RequestParam(required = false) ExpertVerificationStatus verificationStatus,
            @Parameter(description = "پارامتر param") @RequestParam(required = false) Boolean active) {
        log.info("Updating admin expert profile fields with id: {}", id);
        return ResponseEntity.ok(expertProfileService.updateAdminFields(id, verificationStatus, active));
    }

    @Operation(summary = "حذف پروفایل متخصص بر اساس شناسه")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "پروفایل با موفقیت حذف شد"),
            @ApiResponse(responseCode = "404", description = "پروفایل یافت نشد")
    })




    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting expert profile with id: {}", id);
        expertProfileService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

