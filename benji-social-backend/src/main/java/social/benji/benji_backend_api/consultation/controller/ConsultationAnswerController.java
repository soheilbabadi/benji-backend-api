package social.benji.benji_backend_api.consultation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.consultation.dto.ConsultationAnswerDto;
import social.benji.benji_backend_api.consultation.service.ConsultationAnswerService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/consultation-answers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "پاسخ‌های مشاوره", description = "مدیریت پاسخ‌های نهایی متخصصان")
public class ConsultationAnswerController {

    private final ConsultationAnswerService consultationAnswerService;

    @Operation(summary = "ایجاد پاسخ مشاوره جدید")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationAnswerDto> create(@Valid @RequestBody ConsultationAnswerDto answerDto) {
        log.info("Creating consultation answer");
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationAnswerService.create(answerDto));
    }

    @Operation(summary = "دریافت پاسخ مشاوره بر اساس شناسه")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationAnswerDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching consultation answer with id: {}", id);
        return ResponseEntity.ok(consultationAnswerService.findById(id));
    }

    @Operation(summary = "دریافت تمام پاسخ‌های مشاوره")
    @ApiResponse(responseCode = "200", description = "لیست پاسخ‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationAnswerDto>> findAll() {
        return ResponseEntity.ok(consultationAnswerService.findAll());
    }

    @Operation(summary = "دریافت پاسخ مشاوره من")

    @GetMapping("/me")
    public ResponseEntity<ConsultationAnswerDto> findMine() {
        return ResponseEntity.ok(consultationAnswerService.findMine());
    }

    @Operation(summary = "به‌روزرسانی پاسخ مشاوره")

    @PutMapping("/{id}")
    public ResponseEntity<ConsultationAnswerDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationAnswerDto answerDto) {
        log.info("Updating consultation answer with id: {}", id);
        answerDto.setId(id);
        return ResponseEntity.ok(consultationAnswerService.update(answerDto));
    }

    @Operation(summary = "حذف پاسخ مشاوره بر اساس شناسه")

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting consultation answer with id: {}", id);
        consultationAnswerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

