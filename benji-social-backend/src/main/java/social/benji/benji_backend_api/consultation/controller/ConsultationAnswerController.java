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
@Tag(name = "Consultation Answers", description = "Creates, retrieves, updates, and deletes final expert answers associated with consultations.")
public class ConsultationAnswerController {

    private final ConsultationAnswerService consultationAnswerService;

    @Operation(summary = "Create a consultation answer")

    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ConsultationAnswerDto> create(@Valid @RequestBody ConsultationAnswerDto answerDto) {
        log.info("Creating consultation answer");
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationAnswerService.create(answerDto));
    }

    @Operation(summary = "Get a consultation answer by ID")

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationAnswerDto> findById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Fetching consultation answer with id: {}", id);
        return ResponseEntity.ok(consultationAnswerService.findById(id));
    }

    @Operation(summary = "List consultation answers")
    @ApiResponse(responseCode = "200", description = "لیست پاسخ‌ها با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<ConsultationAnswerDto>> findAll() {
        return ResponseEntity.ok(consultationAnswerService.findAll());
    }

    @Operation(summary = "Get the current user’s consultation answer")

    @GetMapping("/me")
    public ResponseEntity<ConsultationAnswerDto> findMine() {
        return ResponseEntity.ok(consultationAnswerService.findMine());
    }

    @Operation(summary = "Update a consultation answer")

    @PutMapping("/{id}")
    public ResponseEntity<ConsultationAnswerDto> update(
            @Parameter(description = "شناسه مورد") @PathVariable String id,
            @Valid @RequestBody ConsultationAnswerDto answerDto) {
        log.info("Updating consultation answer with id: {}", id);
        answerDto.setId(id);
        return ResponseEntity.ok(consultationAnswerService.update(answerDto));
    }

    @Operation(summary = "Delete a consultation answer")

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable String id) {
        log.info("Deleting consultation answer with id: {}", id);
        consultationAnswerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

