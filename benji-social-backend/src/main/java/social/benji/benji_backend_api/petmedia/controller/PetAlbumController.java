package social.benji.benji_backend_api.petmedia.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import social.benji.benji_backend_api.petmedia.application.AlbumService;
import social.benji.benji_backend_api.petmedia.dto.AlbumResponse;
import social.benji.benji_backend_api.petmedia.dto.CreateAlbumRequest;
import social.benji.benji_backend_api.petmedia.dto.SetCoverRequest;
import social.benji.benji_backend_api.petmedia.dto.UpdateAlbumRequest;
import social.benji.benji_backend_api.petmedia.domain.PetAlbum;
import social.benji.benji_backend_api.usermanagement.security.JwtAuthenticationFilter.UserPrincipal;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Thin REST layer for pet albums. The authenticated JWT principal — never a
 * client-provided owner id — determines ownership; all rules (User -> Pet ->
 * Album chain) live in the services via OwnershipGuard. Every endpoint
 * requires a valid bearer token (JwtAuthenticationFilter + SecurityConfig).
 */
@Tag(name = "PetAlbum", description = "PetAlbum API endpoints")
@RestController
@RequestMapping("/api/v1/pets/{petId}/albums")
public class PetAlbumController {

    private final AlbumService albumService;

    public PetAlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @Operation(summary = "Create", description = "Executes the create endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Resource created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PostMapping
    public ResponseEntity<AlbumResponse> create(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                                @Valid @RequestBody CreateAlbumRequest request,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        PetAlbum album = albumService.createAlbum(principal.id(), petId, request.name(), request.description());
        return ResponseEntity.status(HttpStatus.CREATED).body(AlbumResponse.from(album));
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
    public List<AlbumResponse> list(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        return albumService.listAlbums(petId, principal.id()).stream()
                .map(AlbumResponse::from)
                .toList();
    }

    @Operation(summary = "Get", description = "Executes the get endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found")
    })


    @GetMapping("/{albumId}")
    public AlbumResponse get(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                             @Parameter(description = "album identifier") @PathVariable UUID albumId,
                             @AuthenticationPrincipal UserPrincipal principal) {
        return AlbumResponse.from(albumService.getAlbum(petId, albumId, principal.id()));
    }

    /** Partial update: null fields are left untouched. */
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


    @PatchMapping("/{albumId}")
    public AlbumResponse update(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                @Valid @RequestBody UpdateAlbumRequest request,
                                @AuthenticationPrincipal UserPrincipal principal) {
        PetAlbum album = albumService.updateAlbum(petId, albumId, principal.id(),
                request.name(), request.description());
        return AlbumResponse.from(album);
    }

    /** Hard delete: removes every photo object from object storage and its DB row first. */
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


    @DeleteMapping("/{albumId}")
    public ResponseEntity<HttpStatus> delete(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                       @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                       @AuthenticationPrincipal UserPrincipal principal) {
        albumService.deleteAlbum(petId, albumId, principal.id());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Set cover", description = "Executes the setCover endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Requested resource not found"),
            @ApiResponse(responseCode = "409", description = "Conflict with current resource state"),
            @ApiResponse(responseCode = "422", description = "Unprocessable entity due to validation errors")
    })


    @PutMapping("/{albumId}/cover")
    public AlbumResponse setCover(@Parameter(description = "pet identifier") @PathVariable UUID petId,
                                  @Parameter(description = "album identifier") @PathVariable UUID albumId,
                                  @Valid @RequestBody SetCoverRequest request,
                                  @AuthenticationPrincipal UserPrincipal principal) {
        PetAlbum album = albumService.setCover(petId, albumId, principal.id(), request.photoId());
        return AlbumResponse.from(album);
    }
}
