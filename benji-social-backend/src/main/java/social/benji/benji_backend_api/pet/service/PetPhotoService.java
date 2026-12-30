package social.benji.benji_backend_api.pet.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.domain.PetPhoto;
import social.benji.benji_backend_api.pet.domain.exception.PetErrors;
import social.benji.benji_backend_api.pet.repository.PetPhotoRepository;
import social.benji.benji_backend_api.storage.ObjectStorage;
import social.benji.benji_backend_api.storage.ObjectStorageProperties;

/**
 * Owns pet-photo business rules: validation, image processing into full-size /
 * standard / thumbnail variants, object-storage upload with object-key
 * generation, replacement (all previous variants removed) and size-selectable
 * access URLs. All file bytes go to object storage; PostgreSQL keeps metadata
 * only.
 */
@Slf4j
@Service
public class PetPhotoService {

    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_PHOTO_BYTES = 5L * 1024 * 1024;

    private final PetService pets;
    private final PetPhotoRepository photoRepository;
    private final ObjectStorage storage;
    private final ObjectStorageProperties storageProperties;
    private final ImageProcessingService imageProcessing;
    private final ImageProcessingProperties imageProperties;

    public PetPhotoService(PetService pets,
                           PetPhotoRepository photoRepository,
                           ObjectStorage storage,
                           ObjectStorageProperties storageProperties,
                           ImageProcessingService imageProcessing,
                           ImageProcessingProperties imageProperties) {
        this.pets = pets;
        this.photoRepository = photoRepository;
        this.storage = storage;
        this.storageProperties = storageProperties;
        this.imageProcessing = imageProcessing;
        this.imageProperties = imageProperties;
    }

    @Transactional
    public PetPhoto replacePhoto(UUID petId, UUID ownerId, MultipartFile file) {
        pets.requireOwnedPet(petId, ownerId);

        if (file == null || file.isEmpty()) {
            throw PetErrors.emptyPhoto();
        }
        if (file.getSize() > MAX_PHOTO_BYTES) {
            throw PetErrors.photoTooLarge(MAX_PHOTO_BYTES);
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw PetErrors.unsupportedPhotoContentType(contentType);
        }
        byte[] bytes = readAll(file);
        validateMagicBytes(bytes, contentType);

        UUID photoId = UUID.randomUUID();
        String base = "pets/" + petId + "/photos/" + photoId;
        List<String> uploadedKeys = new ArrayList<>(4);

        try {
            if ("image/webp".equalsIgnoreCase(contentType)) {
                // No decoder/encoder available for WebP (see ImageProcessingService):
                // store the validated original as the single object.
                String objectKey = base + ".webp";
                put(objectKey, bytes, "image/webp");
                uploadedKeys.add(objectKey);

                PetPhoto photo = PetPhoto.builder()
                        .id(photoId)
                        .petId(petId)
                        .objectKey(objectKey)
                        .contentType("image/webp")
                        .fileSizeBytes(bytes.length)
                        .primary(true)
                        .build();
                return commitWithCompensation(petId, photo, uploadedKeys);
            }

            ImageProcessingService.ProcessedPhoto processed;
            try {
                processed = imageProcessing.process(bytes, contentType);
            } catch (RuntimeException e) {
                throw PetErrors.unsupportedPhotoContentType(contentType);
            }

            // object_key: the untouched original when the keep-original policy
            // is on, otherwise the processed full-size variant.
            boolean keepOriginal = imageProperties.keepOriginal();
            String primaryContentType = keepOriginal ? contentType : "image/jpeg";
            byte[] primaryBytes = keepOriginal ? bytes : processed.fullSize().bytes();
            String primaryExtension = keepOriginal ? extensionFor(contentType) : ".jpg";

            String objectKey = base + primaryExtension;
            put(objectKey, primaryBytes, primaryContentType);
            uploadedKeys.add(objectKey);

            String standardKey = base + "-std.jpg";
            put(standardKey, processed.standard().bytes(), "image/jpeg");
            uploadedKeys.add(standardKey);

            String thumbKey = base + "-thumb.jpg";
            put(thumbKey, processed.thumbnail().bytes(), "image/jpeg");
            uploadedKeys.add(thumbKey);

            PetPhoto photo = PetPhoto.builder()
                    .id(photoId)
                    .petId(petId)
                    .objectKey(objectKey)
                    .standardObjectKey(standardKey)
                    .thumbnailObjectKey(thumbKey)
                    .contentType(primaryContentType)
                    .fileSizeBytes(primaryBytes.length)
                    .primary(true)
                    .build();
            return commitWithCompensation(petId, photo, uploadedKeys);
        } catch (BenjiCustomException e) {
            throw e;
        } catch (RuntimeException e) {
            compensate(uploadedKeys, petId);
            throw e;
        }
    }

    /**
     * Persists the row then removes the previous photo(s). On DB failure every
     * object uploaded for this photo is deleted (compensation), matching the
     * upload-first strategy: a DB row pointing at missing bytes is worse than
     * an orphaned object.
     */
    private PetPhoto commitWithCompensation(UUID petId, PetPhoto photo, List<String> uploadedKeys) {
        try {
            PetPhoto saved = photoRepository.saveAndFlush(photo);
            removePreviousPhotos(petId, photo.getId());
            return saved;
        } catch (RuntimeException e) {
            compensate(uploadedKeys, petId);
            throw e;
        }
    }

    private void compensate(List<String> uploadedKeys, UUID petId) {
        for (String key : uploadedKeys) {
            try {
                storage.delete(storageProperties.bucketName(), key);
            } catch (RuntimeException cleanupFailure) {
                log.warn("Could not compensate orphaned pet photo object {} for pet {}",
                        key, petId, cleanupFailure);
            }
        }
    }

    /** Short-lived pre-signed URL so private objects are never publicly readable. */
    @Transactional(readOnly = true)
    public String getPhotoAccessUrl(UUID petId, UUID ownerId, PhotoSize size) {
        pets.requireOwnedPet(petId, ownerId);
        PetPhoto photo = photoRepository.findFirstByPetIdAndPrimaryIsTrue(petId)
                .orElseThrow(PetErrors::photoNotFound);
        return storage.presignedGetUrl(storageProperties.bucketName(),
                resolveObjectKey(photo, size),
                Duration.ofMinutes(storageProperties.presignExpiryMinutes()));
    }

    @Transactional
    public void deletePhoto(UUID petId, UUID ownerId) {
        pets.requireOwnedPet(petId, ownerId);
        // Idempotent: a pet without a photo is not an error; nothing to remove.
        for (PetPhoto photo : photoRepository.findByPetId(petId)) {
            photoRepository.delete(photo);
            for (String key : allObjectKeys(photo)) {
                try {
                    storage.delete(storageProperties.bucketName(), key);
                } catch (RuntimeException e) {
                    throw PetErrors.photoStorageFailure();
                }
            }
        }
    }

    /**
     * Streams the requested photo variant for an authorized owner. The client
     * never learns the bucket or object key.
     */
    @Transactional(readOnly = true)
    public PhotoContent getPhotoContent(UUID petId, UUID ownerId, PhotoSize size) {
        pets.requireOwnedPet(petId, ownerId);
        PetPhoto photo = photoRepository.findFirstByPetIdAndPrimaryIsTrue(petId)
                .orElseThrow(PetErrors::photoNotFound);
        String objectKey = resolveObjectKey(photo, size);
        // Variants are always JPEG; the stored row content type describes the
        // primary object, so report the variant's real type when they differ.
        String contentType = objectKey.equals(photo.getObjectKey())
                ? photo.getContentType()
                : "image/jpeg";
        InputStream in = storage.download(storageProperties.bucketName(), objectKey);
        return new PhotoContent(in, contentType, storageSize(photo, objectKey));
    }

    /** Photo bytes plus metadata for HTTP streaming. */
    public record PhotoContent(InputStream content, String contentType, long sizeBytes) {
    }

    /**
     * Maps the requested size onto a stored object key. Missing variants
     * (photos uploaded before the variant pipeline existed) and the ORIGINAL
     * request when the original is not kept both fall back to the standard
     * variant, then to the primary object key.
     */
    private String resolveObjectKey(PetPhoto photo, PhotoSize size) {
        return switch (size) {
            case ORIGINAL -> firstNonNull(photo.getObjectKey(),
                    photo.getStandardObjectKey());
            case STANDARD -> firstNonNull(photo.getStandardObjectKey(),
                    photo.getObjectKey());
            case THUMB -> firstNonNull(photo.getThumbnailObjectKey(),
                    photo.getStandardObjectKey(), photo.getObjectKey());
        };
    }

    /**
     * Best-effort content length for streaming. The exact stored size is only
     * tracked for the primary object; variants stream without a Content-Length
     * (the servlet chunked-encodes instead), which is safe for browsers.
     */
    private long storageSize(PetPhoto photo, String objectKey) {
        return photo.getObjectKey().equals(objectKey) ? photo.getFileSizeBytes() : -1;
    }

    private void removePreviousPhotos(UUID petId, UUID keepId) {
        photoRepository.findByPetId(petId).stream()
                .filter(p -> !p.getId().equals(keepId))
                .forEach(p -> {
                    photoRepository.delete(p);
                    for (String key : allObjectKeys(p)) {
                        storage.delete(storageProperties.bucketName(), key);
                    }
                });
    }

    private static List<String> allObjectKeys(PetPhoto photo) {
        List<String> keys = new ArrayList<>(3);
        keys.add(photo.getObjectKey());
        if (photo.getStandardObjectKey() != null) {
            keys.add(photo.getStandardObjectKey());
        }
        if (photo.getThumbnailObjectKey() != null) {
            keys.add(photo.getThumbnailObjectKey());
        }
        return keys;
    }

    private static String firstNonNull(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null) {
                return candidate;
            }
        }
        throw PetErrors.photoNotFound();
    }

    private void put(String objectKey, byte[] bytes, String contentType) {
        try {
            storage.put(storageProperties.bucketName(), objectKey,
                    new ByteArrayInputStream(bytes), bytes.length, contentType);
        } catch (RuntimeException e) {
            log.warn("Object storage upload failed for {}", objectKey);
            throw PetErrors.photoStorageFailure();
        }
    }

    private static byte[] readAll(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw PetErrors.emptyPhoto();
        }
    }

    private void validateMagicBytes(byte[] bytes, String contentType) {
        if (bytes.length < 3) {
            throw PetErrors.emptyPhoto();
        }
        boolean matches = switch (contentType.toLowerCase()) {
            case "image/jpeg" -> (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8;
            case "image/png" -> bytes[0] == (byte) 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
            case "image/webp" -> bytes.length >= 12
                    && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
            default -> false;
        };
        if (!matches) {
            throw PetErrors.unsupportedPhotoContentType(contentType);
        }
    }

    private String extensionFor(String contentType) {
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}