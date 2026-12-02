package social.benji.benji_backend_api.petmedia.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import social.benji.benji_backend_api.petmedia.application.PhotoService;
import social.benji.benji_backend_api.petmedia.domain.PetAlbumMedia;
import social.benji.benji_backend_api.petmedia.dto.AccessUrlResponse;
import social.benji.benji_backend_api.petmedia.dto.MovePhotoRequest;
import social.benji.benji_backend_api.petmedia.dto.PhotoResponse;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Thin REST layer for photos inside pet albums. Bytes are handled as multipart
 * uploads (validated/normalized server-side by PhotoService); clients never
 * receive object keys — image access goes through short-lived pre-signed URLs.
 * Ownership is always derived from the authenticated JWT principal.
 */
@Tag(name = "PetPhoto", description = "PetPhoto API endpoints")
@RestController
@RequestMapping("/api/v1/pets/{petId}/albums/{albumId}/photos")
public class PetPhotoController {

    private final PhotoService photoService;

    public PetPhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    /** Multipart upload; up to 20 files per request, each validated + normalized. */
    @Operation(summary = "Upload", description = "Executes the upload endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<PhotoResponse>> upload(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                                      @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                                      @RequestPart("files") List<MultipartFile> files,
                                                      @AuthenticationPrincipal UserPrincipal principal) {
        List<PetAlbumMedia> saved = photoService.uploadPhotos(petId, albumId, principal.id(), files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved.stream().map(PhotoResponse::from).toList());
    }

    @Operation(summary = "List", description = "Executes the list endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping
    public List<PhotoResponse> list(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                    @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        return photoService.listPhotos(petId, albumId, principal.id()).stream()
                .map(PhotoResponse::from)
                .toList();
    }

    /** Short-lived pre-signed GET URL; the bucket policy stays private. */
    @Operation(summary = "Access url", description = "Executes the accessUrl endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping("/{photoId}/url")
    public AccessUrlResponse accessUrl(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                       @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                       @Parameter(description = "photo identifier") @PathVariable UUID photoId,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        String url = photoService.getAccessUrl(petId, albumId, photoId, principal.id());
        return new AccessUrlResponse(url);
    }

    @Operation(summary = "Delete", description = "Executes the delete endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @DeleteMapping("/{photoId}")
    public ResponseEntity<HttpStatus> delete(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                       @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                       @Parameter(description = "photo identifier") @PathVariable UUID photoId,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        photoService.deletePhoto(petId, albumId, photoId, principal.id());
        return ResponseEntity.noContent().build();
    }

    /** Logical move only: re-points the DB row; the MinIO object keeps its key. */
    @Operation(summary = "Move", description = "Executes the move endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PutMapping("/{photoId}/move")
    public PhotoResponse move(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                              @Parameter(description = "album identifier") @PathVariable UUID albumId,
                              @Parameter(description = "photo identifier") @PathVariable UUID photoId,
                              @Valid @RequestBody MovePhotoRequest request,
                              @AuthenticationPrincipal UserPrincipal principal) {
        PetAlbumMedia moved = photoService.movePhoto(petId, albumId, photoId,
                request.targetAlbumId(), principal.id());
        return PhotoResponse.from(moved);
    }
}
