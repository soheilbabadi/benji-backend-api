package social.benji.benji_backend_api.pet.controller;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import social.benji.benji_backend_api.pet.controller.dto.CreatePetLifeRecordEntryRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordEntryResponse;
import social.benji.benji_backend_api.pet.controller.dto.TimelineEventResponse;
import social.benji.benji_backend_api.pet.controller.dto.UpdatePetLifeRecordEntryRequest;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

@RestController
@RequestMapping("/api/v1/pets/{petId}")
public class PetLifeRecordController {

    private final PetLifeRecordService service;

    public PetLifeRecordController(PetLifeRecordService service) {
        this.service = service;
    }

    @PostMapping("/life-record/entries")
    public ResponseEntity<PetLifeRecordEntryResponse> create(
            @PathVariable UUID petId,
            @Valid @RequestBody CreatePetLifeRecordEntryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        PetLifeRecordEntryResponse response = service.create(petId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/life-record/entries")
    public Page<PetLifeRecordEntryResponse> list(
            @PathVariable UUID petId,
            @RequestParam(required = false) PetLifeRecordEventType eventType,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        return service.list(petId, principal.id(), eventType, from, to, pageable);
    }

    @PatchMapping("/life-record/entries/{entryId}")
    public PetLifeRecordEntryResponse update(
            @PathVariable UUID petId,
            @PathVariable UUID entryId,
            @Valid @RequestBody UpdatePetLifeRecordEntryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return service.update(petId, entryId, principal.id(), request);
    }

    @DeleteMapping("/life-record/entries/{entryId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID petId,
            @PathVariable UUID entryId,
            @AuthenticationPrincipal UserPrincipal principal) {
        service.delete(petId, entryId, principal.id());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/timeline")
    public Page<TimelineEventResponse> timeline(
            @PathVariable UUID petId,
            @RequestParam(required = false) PetLifeRecordEventType eventType,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        return service.timeline(petId, principal.id(), eventType, from, to, pageable);
    }
}
