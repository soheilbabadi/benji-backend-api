package social.benji.benji_backend_api.lostfound.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementImageEntity;
import social.benji.benji_backend_api.lostfound.domain.LostFoundAdvertisementEntity;
import social.benji.benji_backend_api.lostfound.service.AdvertisementImageService;
import social.benji.benji_backend_api.lostfound.service.LostFoundAdvertisementService;
import social.benji.benji_backend_api.lostfound.web.dto.LostFoundDtos.*;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import social.benji.benji_backend_api.payment.application.PaymentUseCase;
import social.benji.benji_backend_api.payment.application.dto.PaymentResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Authenticated advertiser endpoints. The acting user id comes ONLY from the JWT principal —
 * never from a request body or query param. There is deliberately NO endpoint that sets status
 * to PUBLISHED: Lost activation happens exclusively via the verified payment event.
 */
@Tag(name = "Controller", description = "Controller API endpoints")
@RestController
@RequestMapping("/api/v1/lost-found")
class LostFoundUserController {

    private final LostFoundAdvertisementService service;
    private final AdvertisementImageService imageService;
    private final LostFoundMapper mapper;
    private final PaymentUseCase paymentUseCase;

    LostFoundUserController(LostFoundAdvertisementService service,
                            AdvertisementImageService imageService,
                            LostFoundMapper mapper,
                            PaymentUseCase paymentUseCase) {
        this.service = service;
        this.imageService = imageService;
        this.mapper = mapper;
        this.paymentUseCase = paymentUseCase;
    }

    @Operation(summary = "Create lost", description = "Executes the createLost endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping("/ads/lost")
    public ResponseEntity<ManagedAdvertisementDto> createLost(
            @Valid @RequestBody CreateLostRequest body,
            @AuthenticationPrincipal UserPrincipal me) {
        LostFoundAdvertisementEntity ad = service.createLost(me.id(), mapper.fromCreate(body));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toManaged(ad));
    }

    @Operation(summary = "Create found", description = "Executes the createFound endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping("/ads/found")
    public ResponseEntity<ManagedAdvertisementDto> createFound(
            @Valid @RequestBody CreateFoundRequest body,
            @AuthenticationPrincipal UserPrincipal me) {
        LostFoundAdvertisementEntity ad = service.createFound(me.id(), mapper.fromCreate(body));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toManaged(ad));
    }

    @Operation(summary = "My ads", description = "Executes the myAds endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping("/ads")
    public Page<ManagedAdvertisementDto> myAds(@AuthenticationPrincipal UserPrincipal me,
                                               @PageableDefault(size = 20) Pageable pageable) {
        return service.myAdvertisements(me.id(), pageable).map(mapper::toManaged);
    }

    @Operation(summary = "Get my ad", description = "Executes the getMyAd endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping("/ads/{publicId}")
    public ManagedAdvertisementDto getMyAd(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                           @AuthenticationPrincipal UserPrincipal me) {
        return mapper.toManaged(service.getManaged(me.id(), publicId));
    }

    /** Edit allowed only in REJECTED; type, pet link and status are immutable here. */
    @Operation(summary = "Update", description = "Executes the update endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PatchMapping("/ads/{publicId}")
    public ManagedAdvertisementDto update(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                          @Valid @RequestBody UpdateAdvertisementRequest body,
                                          @AuthenticationPrincipal UserPrincipal me) {
        LostFoundAdvertisementEntity ad = service.updateDraft(me.id(), publicId, a -> {
            if (body.animalName() != null) a.setAnimalName(body.animalName());
            if (body.sex() != null) a.setSex(body.sex());
            if (body.color() != null) a.setColor(body.color());
            if (body.distinguishingCharacteristics() != null) a.setDistinguishingCharacteristics(body.distinguishingCharacteristics());
            if (body.description() != null) a.setDescription(body.description());
            if (body.incidentAt() != null) a.setIncidentAt(body.incidentAt());
            if (body.country() != null) a.setCountry(body.country());
            if (body.city() != null) a.setCity(body.city());
            if (body.area() != null) a.setArea(body.area());
            if (body.latitude() != null) a.setLatitude(body.latitude());
            if (body.longitude() != null) a.setLongitude(body.longitude());
            if (body.locationPrecision() != null) a.setLocationPrecision(body.locationPrecision());
            if (body.contactMethod() != null) a.setContactMethod(body.contactMethod());
            if (body.contactPhoneE164() != null) a.setContactPhoneE164(body.contactPhoneE164());
            if (body.rewardAmountIrr() != null) a.setRewardAmountIrr(body.rewardAmountIrr());
        });
        return mapper.toManaged(ad);
    }

    @Operation(summary = "Initiate lost payment", description = "Executes the initiateLostPayment endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping("/ads/{publicId}/payment")
    public PaymentResponse initiateLostPayment(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                               @Parameter(description = "idempotencyKey parameter") @RequestParam @jakarta.validation.constraints.NotBlank String idempotencyKey,
                                               @AuthenticationPrincipal UserPrincipal me) {
        var request = service.prepareLostPayment(me.id(), publicId, idempotencyKey);
        return paymentUseCase.createPayment(me.id(), request);
    }

    /** Permanent resolution: remove the Lost advertisement and its advertisement-specific data. */
    @Operation(summary = "Resolve", description = "Executes the resolve endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping("/ads/{publicId}/resolve")
    public ResponseEntity<Void> resolve(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                           @Valid @RequestBody ResolveRequest body,
                                           @AuthenticationPrincipal UserPrincipal me) {
        service.resolve(me.id(), publicId, body.note());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Resubmit", description = "Executes the resubmit endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping("/ads/{publicId}/resubmit")
    public ManagedAdvertisementDto resubmit(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                           @AuthenticationPrincipal UserPrincipal me) {
        return mapper.toManaged(service.resubmit(me.id(), publicId));
    }

    @Operation(summary = "Close", description = "Executes the close endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @DeleteMapping("/ads/{publicId}")
    public ResponseEntity<Void> close(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                         @AuthenticationPrincipal UserPrincipal me) {
        service.cancelOrClose(me.id(), publicId);
        return ResponseEntity.noContent().build();
    }

    // ---- Images (max 5 × 5MB, JPEG/PNG/WebP, private MinIO storage) ---------------------------

    @Operation(summary = "Upload image", description = "Executes the uploadImage endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping(value = "/ads/{publicId}/images", consumes = "multipart/form-data")
    public ResponseEntity<ImageDto> uploadImage(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                                @Parameter(description = "file parameter") @RequestParam("file") MultipartFile file,
                                                @AuthenticationPrincipal UserPrincipal me) {
        try {
            AdvertisementImageEntity img = imageService.upload(
                    me.id(), publicId, file.getContentType(), file.getBytes());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ImageDto(img.getId(), img.getContentType(), img.getSizeBytes(), img.getSortOrder()));
        } catch (IOException e) {
            throw new BenjiCustomException.ApplicationServerException("Could not read upload: " + e.getMessage());
        }
    }

    @Operation(summary = "Delete image", description = "Executes the deleteImage endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @DeleteMapping("/ads/{publicId}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                            @Parameter(description = "image identifier") @PathVariable UUID imageId,
                                            @AuthenticationPrincipal UserPrincipal me) {
        imageService.delete(me.id(), publicId, imageId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List images", description = "Executes the listImages endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping("/ads/{publicId}/images")
    public List<ImageDto> listImages(@Parameter(description = "public identifier") @PathVariable UUID publicId,
                                     @AuthenticationPrincipal UserPrincipal me) {
        service.getManaged(me.id(), publicId); // ownership gate before listing
        return imageService.list(publicId).stream()
                .map(i -> new ImageDto(i.getId(), i.getContentType(), i.getSizeBytes(), i.getSortOrder()))
                .toList();
    }
}
