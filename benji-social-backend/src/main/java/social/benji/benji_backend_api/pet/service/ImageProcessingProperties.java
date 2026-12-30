package social.benji.benji_backend_api.pet.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Tunables for {@link ImageProcessingService}: the per-variant size caps, the
 * JPEG quality, and whether the untouched original upload is kept alongside
 * the processed full-size variant. Defaults live in the compact constructor.
 */
@ConfigurationProperties(prefix = "app.image-processing")
public record ImageProcessingProperties(
        int fullSizeMaxDimension,
        int standardMaxDimension,
        int thumbnailMaxDimension,
        int maxSourceDimension,
        float jpegQuality,
        boolean keepOriginal) {

    public ImageProcessingProperties {
        if (fullSizeMaxDimension <= 0) {
            fullSizeMaxDimension = 2000;
        }
        if (standardMaxDimension <= 0) {
            standardMaxDimension = 800;
        }
        if (thumbnailMaxDimension <= 0) {
            thumbnailMaxDimension = 300;
        }
        if (maxSourceDimension <= 0) {
            // Decompression-bomb guard: well above any real camera output,
            // far below what a crafted image could expand to in memory.
            maxSourceDimension = 20000;
        }
        if (jpegQuality <= 0 || jpegQuality > 1f) {
            jpegQuality = 0.82f;
        }
    }
}