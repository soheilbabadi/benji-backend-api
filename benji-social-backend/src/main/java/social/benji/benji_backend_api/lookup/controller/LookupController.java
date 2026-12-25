package social.benji.benji_backend_api.lookup.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import social.benji.benji_backend_api.lookup.dto.CreateLookupDto;
import social.benji.benji_backend_api.lookup.dto.LookupDto;
import social.benji.benji_backend_api.lookup.dto.UpdateLookupDto;
import social.benji.benji_backend_api.lookup.service.LookupService;

import java.util.List;
import io.swagger.v3.oas.annotations.Parameter;

/**
 * REST controller exposing the lookup/reference-data service layer.
 *
 * <p>Read endpoints are intended for client apps (dropdowns, filters);
 * write endpoints (POST/PATCH/PUT/DELETE) are admin operations.</p>
 */
@RestController
@RequestMapping("/api/lookups")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reference Lookups", description = "Serves active reference values and categories, with administrator operations to create, edit, activate, replace, and delete lookup entries.")
public class LookupController {

    private final LookupService lookupService;

    // ------------------------------------------------------------------ read

    @Operation(summary = "List active reference values")
    @ApiResponse(responseCode = "200", description = "لیست مقادیر فعال با موفقیت دریافت شد")
    @GetMapping
    public ResponseEntity<List<LookupDto>> listActive() {
        return ResponseEntity.ok(lookupService.listActive());
    }

    @Operation(summary = "List available lookup categories")
    @ApiResponse(responseCode = "200", description = "لیست دسته‌بندی‌ها با موفقیت دریافت شد")
    @GetMapping("/categories")
    public ResponseEntity<List<String>> listCategories() {
        return ResponseEntity.ok(lookupService.listCategories());
    }

    @Operation(summary = "Get a reference value by ID")

    @GetMapping("/{id}")
    public ResponseEntity<LookupDto> findById(@Parameter(description = "شناسه مورد") @PathVariable Long id) {
        log.info("Fetching lookup with id: {}", id);
        return ResponseEntity.ok(lookupService.findById(id));
    }

    @Operation(summary = "List active values in a lookup category")

    @GetMapping("/category/{category}")
    public ResponseEntity<List<LookupDto>> listByCategory(@Parameter(description = "شناسه مورد") @PathVariable String category) {
        return ResponseEntity.ok(lookupService.listByCategory(category));
    }

    @Operation(summary = "List lookup values in a category including inactive values")
    @ApiResponse(responseCode = "200", description = "لیست کامل مقادیر با موفقیت دریافت شد")
    @GetMapping("/category/{category}/all")
    public ResponseEntity<List<LookupDto>> listAllByCategory(@Parameter(description = "پارامتر category") @PathVariable String category,
                                                             @Parameter(description = "پارامتر param") @RequestParam(defaultValue = "true") boolean includeInactive) {
        return ResponseEntity.ok(includeInactive
                ? lookupService.listAllByCategory(category)
                : lookupService.listByCategory(category));
    }

    @Operation(summary = "Get a reference value by category and code")

    @GetMapping("/category/{category}/code/{code}")
    public ResponseEntity<LookupDto> findByCategoryAndCode(@Parameter(description = "پارامتر category") @PathVariable String category,
                                                           @Parameter(description = "شناسه مورد") @PathVariable String code) {
        return ResponseEntity.ok(lookupService.findByCategoryAndCode(category, code));
    }

    // ----------------------------------------------------------------- write

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a reference value")

    @PostMapping
    public ResponseEntity<LookupDto> create(@Valid @RequestBody CreateLookupDto dto) {
        log.info("Creating lookup item category={} code={}", dto.getCategory(), dto.getCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(lookupService.create(dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Partially update a reference value")

    @PatchMapping("/{id}")
    public ResponseEntity<LookupDto> update(@Parameter(description = "شناسه مورد") @PathVariable Long id,
                                            @Valid @RequestBody UpdateLookupDto dto) {
        log.info("Partially updating lookup with id: {}", id);
        return ResponseEntity.ok(lookupService.update(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Set a reference value’s active state")

    @PatchMapping("/{id}/active")
    public ResponseEntity<LookupDto> setActive(@Parameter(description = "شناسه مورد") @PathVariable Long id,
                                               @Parameter(description = "پارامتر param") @RequestParam boolean active) {
        log.info("Setting lookup id={} active={}", id, active);
        return ResponseEntity.ok(lookupService.setActive(id, active));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Replace a reference value")

    @PutMapping("/{id}")
    public ResponseEntity<LookupDto> replace(@Parameter(description = "شناسه مورد") @PathVariable Long id,
                                             @Valid @RequestBody CreateLookupDto dto) {
        log.info("Full replacement of lookup with id: {}", id);
        return ResponseEntity.ok(lookupService.update(id, toUpdateDto(dto)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a reference value")

    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteById(@Parameter(description = "شناسه مورد") @PathVariable Long id) {
        log.info("Deleting lookup with id: {}", id);
        lookupService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Maps a creation payload onto a partial-update payload (category is immutable by design). */
    private static UpdateLookupDto toUpdateDto(CreateLookupDto create) {
        return UpdateLookupDto.builder()
                .code(create.getCode())
                .title(create.getTitle())
                .description(create.getDescription())
                .active(create.getActive())
                .sortOrder(create.getSortOrder())
                .build();
    }
}
