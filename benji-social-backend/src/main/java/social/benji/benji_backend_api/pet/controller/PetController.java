package social.benji.benji_backend_api.pet.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import social.benji.benji_backend_api.pet.domain.Breed;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.valueobject.PetSpecies;
import social.benji.benji_backend_api.pet.repository.BreedRepository;
import social.benji.benji_backend_api.pet.repository.PetPhotoRepository;
import social.benji.benji_backend_api.pet.service.PhotoSize;
import social.benji.benji_backend_api.pet.service.PetLostProfileService;
import social.benji.benji_backend_api.pet.service.PetPhotoService;
import social.benji.benji_backend_api.pet.service.PetProfileService;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.controller.dto.BreedResponse;
import social.benji.benji_backend_api.pet.controller.dto.CreatePetRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetResponse;
import social.benji.benji_backend_api.pet.controller.dto.PetSummary;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.CreateRequest;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.TimelineResponse;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.UpdateRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdateBasicInfoRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdateBehaviorRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdateIdentificationRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdateNutritionRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdatePetRequest;
import social.benji.benji_backend_api.pet.controller.dto.UpdatePhysicalRequest;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

/**
 * Thin REST layer. The authenticated principal — never a client-provided owner
 * id — determines ownership; all rules live in the services.
 */
@RestController
@RequestMapping("/api/v1/pets")
@Tag(name = "Pet Profiles & Life Records", description = "Manages owner-scoped pet profiles, profile sections and lifecycle states, profile photos, breeds, and pet life-record timelines.")
public class PetController {

    private static final String AUTH_REQUIRED = "Requires a Bearer JWT; every operation is scoped to the authenticated owner (foreign pets appear as 404).";

    private final PetService petService;
    private final PetProfileService petProfileService;
    private final PetLostProfileService petLostProfileService;
    private final PetPhotoService petPhotoService;
    private final BreedRepository breedRepository;
    private final PetPhotoRepository petPhotoRepository;
    private final PetLifeRecordService petLifeRecordService;

    public PetController(PetService petService,
                         PetProfileService petProfileService,
                         PetLostProfileService petLostProfileService,
                         PetPhotoService petPhotoService,
                         BreedRepository breedRepository,
                         PetPhotoRepository petPhotoRepository,
                         PetLifeRecordService petLifeRecordService) {
        this.petService = petService;
        this.petProfileService = petProfileService;
        this.petLostProfileService = petLostProfileService;
        this.petPhotoService = petPhotoService;
        this.breedRepository = breedRepository;
        this.petPhotoRepository = petPhotoRepository;
        this.petLifeRecordService = petLifeRecordService;
    }

    @Operation(summary = "Register a pet for the authenticated owner", description = "Only name and species (DOG/CAT) are required; every other attribute may be completed later. ")

    @PostMapping
    public ResponseEntity<PetResponse> create(@Valid @RequestBody CreatePetRequest request,
                                              @AuthenticationPrincipal UserPrincipal principal) {
        Pet pet = petProfileService.create(principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(pet));
    }

    @Operation(summary = "List the authenticated owner’s pets", description = "Default list shows active pets only; archived/deceased/lost/found/rehomed via ?includeArchived=true.")

    @ApiResponse(responseCode = "200", description = "Pet summaries for the authenticated owner")
    @GetMapping
    public List<PetSummary> list(@Parameter(description = "includeArchived parameter") @RequestParam(defaultValue = "false") boolean includeArchived,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        List<Pet> pets = petService.listMyPets(principal.id(), includeArchived);
        Map<UUID, String> breedNames = breedNames(pets);
        return pets.stream()
                .map(pet -> PetSummary.of(pet, breedName(breedNames, pet), hasPhoto(pet.getId())))
                .toList();
    }

    @Operation(summary = "Get an owned pet profile")

    @GetMapping("/{petId}")
    public PetResponse get(@Parameter(description = "Pet id") @PathVariable UUID petId,
                           @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Add an entry to a pet life record", description = "The entry is owned by the path pet and created by the authenticated principal.")

    @PostMapping("/{petId}/life-record/entries")
    public ResponseEntity<EntryResponse> createLifeRecordEntry(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Valid @RequestBody CreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        EntryResponse response = petLifeRecordService.create(petId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List a pet’s life-record entries")
    @GetMapping("/{petId}/life-record/entries")
    public Page<EntryResponse> listLifeRecordEntries(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "eventType parameter") @RequestParam(required = false) PetLifeRecordEventType eventType,
            @Parameter(description = "from parameter") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "to parameter") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        return petLifeRecordService.list(petId, principal.id(), eventType, from, to, pageable);
    }

    @Operation(summary = "Update a pet life-record entry")
    @PatchMapping("/{petId}/life-record/entries/{entryId}")
    public EntryResponse updateLifeRecordEntry(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "entry identifier") @PathVariable UUID entryId,
            @Valid @RequestBody UpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return petLifeRecordService.update(petId, entryId, principal.id(), request);
    }

    @Operation(summary = "Delete a pet life-record entry")
    @DeleteMapping("/{petId}/life-record/entries/{entryId}")
    public ResponseEntity<Void> deleteLifeRecordEntry(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "entry identifier") @PathVariable UUID entryId,
            @AuthenticationPrincipal UserPrincipal principal) {
        petLifeRecordService.delete(petId, entryId, principal.id());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "View a pet timeline of recorded and profile-derived events", description = "Combines persisted life records with derived events from the pet profile. ")

    @GetMapping("/{petId}/timeline")
    public Page<TimelineResponse> timeline(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "eventType parameter") @RequestParam(required = false) PetLifeRecordEventType eventType,
            @Parameter(description = "from parameter") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "to parameter") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal) {
        return petLifeRecordService.timeline(petId, principal.id(), eventType, from, to, pageable);
    }

    /**
     * Legacy whole-profile PATCH kept for backward compatibility. Null fields
     * stay unchanged; blank strings clear optional values. New clients should
     * prefer the section-specific endpoints below.
     */
    @Operation(summary = "Update a pet profile using the legacy whole-profile request", description = "PATCH semantics: null = unchanged, blank string clears optional text. ")

    @PatchMapping("/{petId}")
    public PetResponse update(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                              @Valid @RequestBody UpdatePetRequest request,
                              @AuthenticationPrincipal UserPrincipal principal) {
        Pet pet = petService.update(petId, principal.id(), request.name(), request.breedId(),
                request.sex(), request.dateOfBirth(), request.color(),
                request.weightKg(), request.microchipNumber(),
                request.neutered(), request.coatColor(),
                request.city(), request.bio());
        applyLegacyExtras(pet, request);
        return toResponse(pet);
    }

    @Operation(summary = "Update a pet’s basic information", description = "Section 1 of the profile. Null = unchanged; blank string clears optional text.")

    @PatchMapping("/{petId}/basic-info")
    public PetResponse updateBasicInfo(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                       @Valid @RequestBody UpdateBasicInfoRequest request,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petProfileService.updateBasicInfo(petId, principal.id(), request));
    }

    @Operation(summary = "Update a pet’s physical characteristics", description = "Section 2. currentWeightKg is a snapshot only; weight history is a separate module.")

    @PatchMapping("/{petId}/physical")
    public PetResponse updatePhysical(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                      @Valid @RequestBody UpdatePhysicalRequest request,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petProfileService.updatePhysical(petId, principal.id(), request));
    }

    @Operation(summary = "Update a pet’s identification details", description = "Section 3. Microchip numbers are normalized (spaces/dashes stripped) and must match [A-Za-z0-9]{10,15}.")

    @PatchMapping("/{petId}/identification")
    public PetResponse updateIdentification(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                            @Valid @RequestBody UpdateIdentificationRequest request,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petProfileService.updateIdentification(petId, principal.id(), request));
    }

    @Operation(summary = "Update a pet’s behavior and lifestyle details", description = "Section 4. A non-null temperament list REPLACES the stored tags; an empty list clears them.")

    @PatchMapping("/{petId}/behavior")
    public PetResponse updateBehavior(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                      @Valid @RequestBody UpdateBehaviorRequest request,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petProfileService.updateBehavior(petId, principal.id(), request));
    }

    @Operation(summary = "Update a pet’s nutrition details", description = "Section 5. Daily meal count and food amount must be positive when provided.")

    @PatchMapping("/{petId}/nutrition")
    public PetResponse updateNutrition(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                       @Valid @RequestBody UpdateNutritionRequest request,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        return toResponse(petProfileService.updateNutrition(petId, principal.id(), request));
    }

    /** Maps DELETE to archive: physical deletion would destroy the life record. */
    @Operation(summary = "Archive an owned pet profile", description = "Soft delete: moves the profile to ARCHIVED. Physical deletion is not supported.")

    @DeleteMapping("/{petId}")
    public ResponseEntity<HttpStatus> archive(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        petService.archive(petId, principal.id());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Restore an archived pet profile")

    @PostMapping("/{petId}/restore")
    public PetResponse restore(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                               @AuthenticationPrincipal UserPrincipal principal) {
        petService.restore(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Mark an owned pet as deceased", description = "Terminal state: the profile becomes a permanent, read-only record.")

    @PostMapping("/{petId}/deceased")
    public PetResponse markDeceased(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        petService.markDeceased(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Mark an owned pet as lost", description = "ACTIVE or FOUND -> LOST. Automatically creates the matching Lost & Found advertisement (normal moderation/payment rules apply); repeated requests never duplicate it.")

    @PostMapping("/{petId}/status/lost")
    public PetResponse markLost(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                @AuthenticationPrincipal UserPrincipal principal) {
        petLostProfileService.markLostAndCreateAdvertisement(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Mark an owned pet as found", description = "Profile marker only (LOST or FOUND -> FOUND). Independent from Lost & Found advertisements.")

    @PostMapping("/{petId}/status/found")
    public PetResponse markFound(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        petProfileService.markFound(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Return a lost or found pet profile to active status", description = "LOST or FOUND -> ACTIVE. Recovering a lost pet also deactivates its automatically created Lost & Found advertisement; manual advertisements are untouched.")

    @PostMapping("/{petId}/status/recovered")
    public PetResponse markRecovered(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                     @AuthenticationPrincipal UserPrincipal principal) {
        petLostProfileService.markRecoveredAndDeactivateAdvertisement(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    @Operation(summary = "Mark an owned pet as rehomed", description = "Terminal state: the profile freezes like DECEASED.")

    @PostMapping("/{petId}/status/rehomed")
    public PetResponse markRehomed(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                   @AuthenticationPrincipal UserPrincipal principal) {
        petProfileService.markRehomed(petId, principal.id());
        return toResponse(petService.getOwnedPet(petId, principal.id()));
    }

    /** Replacing the profile photo fully removes the previous one (object storage + DB). */
    @Operation(summary = "Upload or replace a pet profile photo", description = "multipart/form-data image upload; the previous object is deleted after the new one succeeds.")

    @PutMapping(value = "/{petId}/photo", consumes = "multipart/form-data")
    public ResponseEntity<HttpStatus> uploadPhoto(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                            @RequestPart("file") MultipartFile file,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        petPhotoService.replacePhoto(petId, principal.id(), file);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get a short-lived pet profile photo URL", description = "size selects the variant: original | standard | thumb. Default: standard.")

    @GetMapping("/{petId}/photo-url")
    public Map<String, String> photoUrl(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                        @Parameter(description = "size variant: original, standard or thumb (default standard)")
                                        @RequestParam(name = "size", defaultValue = "standard") String size,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        return Map.of("url", petPhotoService.getPhotoAccessUrl(petId, principal.id(), PhotoSize.from(size)));
    }

    /** Streams the profile photo bytes; ownership enforced, storage details hidden. */
    @Operation(summary = "Stream an owned pet’s profile photo", description = "size selects the variant: original | standard | thumb. Default: standard. Streams raw bytes with the stored content type; internal storage paths are never exposed.")

    @GetMapping("/{petId}/photo")
    ResponseEntity<org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody> getPhoto(
            @Parameter(description = "pet identifier") @PathVariable UUID petId,
            @Parameter(description = "size variant: original, standard or thumb (default standard)")
            @RequestParam(name = "size", defaultValue = "standard") String size,
            @AuthenticationPrincipal UserPrincipal principal) {
        PetPhotoService.PhotoContent photo = petPhotoService.getPhotoContent(petId, principal.id(), PhotoSize.from(size));
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.parseMediaType(photo.contentType()));
        if (photo.sizeBytes() > 0) {
            headers.setContentLength(photo.sizeBytes());
        }
        headers.setCacheControl("private, max-age=300");
        return new ResponseEntity<>(out -> {
            try (java.io.InputStream in = photo.content()) {
                in.transferTo(out);
            }
        }, headers, org.springframework.http.HttpStatus.OK);
    }

    @Operation(summary = "Delete an owned pet’s profile photo", description = "Removes the object and the DB row; idempotent 204 when no photo exists.")

    @DeleteMapping("/{petId}/photo")
    public ResponseEntity<HttpStatus> deletePhoto(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        petPhotoService.deletePhoto(petId, principal.id());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List breeds for a pet species", description = "Breed catalog used by breedId validation (a breed must match the pet's species).")
    @ApiResponse(responseCode = "200", description = "Breeds ordered by name")
    @GetMapping("/breeds")
    public List<BreedResponse> breeds(@Parameter(description = "species parameter") @RequestParam PetSpecies species,
                                      @AuthenticationPrincipal UserPrincipal principal) {
        return petService.listBreeds(species).stream().map(BreedResponse::from).toList();
    }

    /**
     * Legacy PATCH extras: applies the newer profile-section fields that were
     * added to UpdatePetRequest without touching the core service signature.
     * Delegates to PetProfileService so validation and PATCH semantics are
     * identical to the section endpoints (null = unchanged, blank clears).
     */
    private void applyLegacyExtras(Pet pet, UpdatePetRequest request) {
        if (request.birthDateEstimated() != null) {
            pet.setBirthDateEstimated(request.birthDateEstimated());
        }
        petProfileService.applyLegacyPhysical(pet, request.weightKg(), request.heightCm(),
                request.bodySize(), request.eyeColor(), request.coatLength(),
                request.physicalDescription());
        petProfileService.applyLegacyIdentification(pet, request.identificationTag(),
                request.registrationNumber(), request.cityLicenseNumber());
        petProfileService.applyLegacyBehavior(pet, request.activityLevel(), request.temperament(),
                request.socialBehavior(), request.goodWithChildren(), request.goodWithOtherPets(),
                request.behavioralNotes());
        petProfileService.applyLegacyNutrition(pet, request.dietType(), request.foodType(),
                request.foodBrand(), request.dailyMealCount(), request.dailyFoodAmountGrams(),
                request.dietaryRestrictions());
        petProfileService.applyLegacyOwnership(pet, request.acquisitionDate(),
                request.acquisitionMethod(), request.originDescription());
    }

    private PetResponse toResponse(Pet pet) {
        String breedName = pet.getBreedId() == null
                ? null
                : breedRepository.findById(pet.getBreedId()).map(Breed::getName).orElse(null);
        return PetResponse.from(pet, breedName, hasPhoto(pet.getId()));
    }

    private boolean hasPhoto(UUID petId) {
        return petPhotoRepository.findFirstByPetIdAndPrimaryIsTrue(petId).isPresent();
    }

    private Map<UUID, String> breedNames(List<Pet> pets) {
        List<UUID> ids = pets.stream().map(Pet::getBreedId).filter(java.util.Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        return breedRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Breed::getId, Breed::getName));
    }

    private String breedName(Map<UUID, String> names, Pet pet) {
        return pet.getBreedId() == null ? null : names.get(pet.getBreedId());
    }
}
