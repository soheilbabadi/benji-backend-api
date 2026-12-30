package social.benji.benji_backend_api.pet.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.ImageWriteParam;
import javax.imageio.IIOImage;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;

/**
 * Produces the full-size, standard and thumbnail variants of an uploaded photo
 * for the pet photo flow.
 *
 * <p>Pipeline per image:
 * <ol>
 *   <li>Decode with ImageIO. If the JPEG carries an EXIF orientation tag, the
 *       pixels are rotated/flipped to match before any resize — phone photos
 *       taken in portrait mode otherwise come out sideways.</li>
 *   <li>Each variant is downscaled to its configured cap with aspect ratio
 *       preserved and never upscaled. All variants are JPEG at the configured
 *       quality: the JDK has no WebP encoder, so photographic output stays
 *       JPEG (WebP is still accepted as an <em>input</em> and passes through
 *       unprocessed — see {@code webpPassthrough}).</li>
 *   <li>Re-encoding writes pixel data only: all EXIF/GPS/ICC metadata is
 *       dropped, so location data never reaches the stored variants.</li>
 * </ol>
 *
 * <p>Format policy (reported decisions): JPEG output at quality 0.82 default;
 * the thumbnail of alpha-capable sources (PNG) is a square center crop so list
 * UIs get uniform tiles, while photographic (JPEG) images keep their aspect
 * ratio at every size.
 */
@Slf4j
@Service
public class ImageProcessingService {

    private final ImageProcessingProperties properties;

    public ImageProcessingService(ImageProcessingProperties properties) {
        this.properties = properties;
    }

    /** One processed variant, ready to be uploaded to object storage. */
    public record Variant(byte[] bytes, String contentType, String extension,
                          int width, int height, long sizeBytes) {
    }

    /**
     * All variants produced from one upload. When {@code webpPassthrough} is
     * true the source could not be processed (WebP) and the caller stores the
     * original bytes as-is.
     */
    public record ProcessedPhoto(
            Variant fullSize,
            Variant standard,
            Variant thumbnail,
            boolean webpPassthrough) {
    }

    /**
     * Decompression-bomb guard: a small file can decode to a huge image (e.g.
     * a few-MB PNG expanding to tens of thousands of pixels per side would
     * need gigabytes of heap). Read dimensions from the image header first and
     * reject anything above the cap before allocating the full raster.
     */
    public void requireDimensionsWithinCap(byte[] input, int maxDimension) {
        try {
            var stream = new javax.imageio.stream.MemoryCacheImageInputStream(
                    new ByteArrayInputStream(input));
            try {
                var readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) {
                    throw new IllegalArgumentException("Unsupported or corrupt image data");
                }
                javax.imageio.ImageReader reader = readers.next();
                try {
                    reader.setInput(stream);
                    int w = reader.getWidth(0);
                    int h = reader.getHeight(0);
                    if (w > maxDimension || h > maxDimension) {
                        throw new DimensionsTooLargeException(w, h, maxDimension);
                    }
                } finally {
                    reader.dispose();
                }
            } finally {
                stream.close();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not decode uploaded image", e);
        }
    }

    /** Raised by {@link #requireDimensionsWithinCap} when either side exceeds the cap. */
    public static class DimensionsTooLargeException extends IllegalArgumentException {
        public DimensionsTooLargeException(int width, int height, int maxDimension) {
            super("Image dimensions %dx%d exceed the maximum of %d px per side"
                    .formatted(width, height, maxDimension));
        }
    }

    /**
     * Decodes the input, applies EXIF orientation, and produces the three
     * variants. Throws {@link IllegalArgumentException} when the bytes cannot
     * be decoded as an image — callers validate content type before this.
     */
    public ProcessedPhoto process(byte[] input, String contentType) {
        if ("image/webp".equalsIgnoreCase(contentType)) {
            // No JDK decoder and no Thumbnailator WebP support; store the
            // original bytes untouched (validated upstream). Reported as a
            // limitation instead of adding another library.
            log.debug("WebP upload passed through without processing");
            return new ProcessedPhoto(null, null, null, true);
        }

        // Defensive re-check: callers must invoke requireDimensionsWithinCap
        // first so a decompression bomb never reaches the full decode below.
        requireDimensionsWithinCap(input, properties.maxSourceDimension());

        BufferedImage source = decode(input);
        BufferedImage oriented = applyOrientation(source, readExifOrientation(input));

        Variant full = variantOf(oriented, properties.fullSizeMaxDimension());
        Variant standard = variantOf(oriented, properties.standardMaxDimension());
        Variant thumb = thumbnailOf(oriented);
        return new ProcessedPhoto(full, standard, thumb, false);
    }

    // ------------------------------------------------------------------
    // Variant production
    // ------------------------------------------------------------------

    /** Downscale to the cap (never upscale), then JPEG-encode at quality. */
    private Variant variantOf(BufferedImage image, int maxDimension) {
        BufferedImage resized = downscale(image, maxDimension);
        byte[] jpeg = encodeJpeg(flattenForJpeg(resized));
        return new Variant(jpeg, "image/jpeg", "jpg",
                resized.getWidth(), resized.getHeight(), jpeg.length);
    }

    /**
     * Alpha-capable sources (PNG) get a square center-crop thumbnail so grid
     * UIs show uniform tiles; photographic sources keep aspect everywhere.
     */
    private Variant thumbnailOf(BufferedImage image) {
        if (!hasAlpha(image)) {
            return variantOf(image, properties.thumbnailMaxDimension());
        }
        int side = Math.min(properties.thumbnailMaxDimension(),
                Math.min(image.getWidth(), image.getHeight()));
        int x = (image.getWidth() - side) / 2;
        int y = (image.getHeight() - side) / 2;
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            Thumbnails.of(flattenForJpeg(image))
                    .sourceRegion(x, y, side, side)
                    .size(side, side)
                    .keepAspectRatio(true)
                    .outputQuality(properties.jpegQuality())
                    .outputFormat("jpg")
                    .toOutputStream(bos);
            byte[] jpeg = bos.toByteArray();
            return new Variant(jpeg, "image/jpeg", "jpg", side, side, jpeg.length);
        } catch (IOException e) {
            throw new IllegalArgumentException("Thumbnail encoding failed", e);
        }
    }

    /**
     * The JPEG writer rejects alpha colorspaces ("Bogus input colorspace"), so
     * alpha images are composited onto white before any JPEG encoding.
     */
    private static BufferedImage flattenForJpeg(BufferedImage image) {
        if (!hasAlpha(image)) {
            return image;
        }
        BufferedImage flat = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        var g = flat.createGraphics();
        g.drawImage(image, 0, 0, java.awt.Color.WHITE, null);
        g.dispose();
        return flat;
    }

    /** Downscale to the cap: aspect preserved, never upscaled. */
    private BufferedImage downscale(BufferedImage image, int maxDimension) {
        int w = image.getWidth();
        int h = image.getHeight();
        if (w <= maxDimension && h <= maxDimension) {
            return image;
        }
        double scale = Math.min((double) maxDimension / w, (double) maxDimension / h);
        int nw = Math.max(1, (int) Math.round(w * scale));
        int nh = Math.max(1, (int) Math.round(h * scale));
        BufferedImage out = new BufferedImage(nw, nh, typeFor(image));
        var g = out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,
                java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(image, 0, 0, nw, nh, null);
        g.dispose();
        return out;
    }

    private static boolean hasAlpha(BufferedImage image) {
        return image.getColorModel().hasAlpha();
    }

    private static int typeFor(BufferedImage image) {
        return hasAlpha(image) ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
    }

    // ------------------------------------------------------------------
    // Decoding + EXIF orientation
    // ------------------------------------------------------------------

    private BufferedImage decode(byte[] input) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(input));
            if (image == null) {
                throw new IllegalArgumentException("Unsupported or corrupt image data");
            }
            return image;
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not decode uploaded image", e);
        }
    }

    /**
     * Reads the EXIF orientation tag (0x0112) straight from the JPEG's APP1
     * segment. ImageIO's metadata tree exposes the APP1 payload only as an
     * opaque "unknown" node, so the TIFF/IFD structure is parsed directly.
     * Returns 0 when absent or malformed — callers treat that as "no
     * rotation needed".
     */
    private int readExifOrientation(byte[] input) {
        try {
            int pos = 2; // skip SOI
            while (pos + 4 <= input.length) {
                if ((input[pos] & 0xFF) != 0xFF) {
                    return 0; // not a marker stream; give up
                }
                int marker = input[pos + 1] & 0xFF;
                if (marker == 0xD9 || marker == 0xDA) {
                    return 0; // EOI or start of scan — no more metadata
                }
                int len = ((input[pos + 2] & 0xFF) << 8) | (input[pos + 3] & 0xFF);
                if (len < 2 || pos + 2 + len > input.length) {
                    return 0;
                }
                if (marker == 0xE1) { // APP1
                    int segStart = pos + 4;
                    int segEnd = pos + 2 + len;
                    // "Exif\0\0" header
                    if (segEnd - segStart >= 6
                            && input[segStart] == 'E' && input[segStart + 1] == 'x'
                            && input[segStart + 2] == 'i' && input[segStart + 3] == 'f'
                            && input[segStart + 4] == 0 && input[segStart + 5] == 0) {
                        return parseExifOrientation(input, segStart + 6, segEnd);
                    }
                }
                pos += 2 + len;
            }
            return 0;
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /**
     * Parses the TIFF header + first IFD of an EXIF payload looking for tag
     * 0x0112 (orientation). Supports both byte orders; SHORT/LONG/RATIONAL
     * value layouts per the EXIF spec.
     */
    private static int parseExifOrientation(byte[] tiff, int start, int end) {
        if (end - start < 8) {
            return 0;
        }
        boolean littleEndian;
        int b0 = tiff[start] & 0xFF;
        int b1 = tiff[start + 1] & 0xFF;
        if (b0 == 'I' && b1 == 'I') {
            littleEndian = true;
        } else if (b0 == 'M' && b1 == 'M') {
            littleEndian = false;
        } else {
            return 0;
        }
        int magic = readU16(tiff, start + 2, littleEndian);
        if (magic != 42) {
            return 0;
        }
        int ifd0 = start + readU32(tiff, start + 4, littleEndian);
        if (ifd0 + 2 > end) {
            return 0;
        }
        int count = readU16(tiff, ifd0, littleEndian);
        for (int i = 0; i < count; i++) {
            int entry = ifd0 + 2 + i * 12;
            if (entry + 12 > end) {
                return 0;
            }
            int tag = readU16(tiff, entry, littleEndian);
            if (tag != 0x0112) {
                continue;
            }
            int type = readU16(tiff, entry + 2, littleEndian);
            // SHORT (3) or LONG (4): the value fits inline in the 4-byte field.
            if (type == 3) {
                return readU16(tiff, entry + 8, littleEndian);
            }
            if (type == 4) {
                return readU32(tiff, entry + 8, littleEndian);
            }
            return 0;
        }
        return 0;
    }

    private static int readU16(byte[] buf, int offset, boolean littleEndian) {
        int b0 = buf[offset] & 0xFF;
        int b1 = buf[offset + 1] & 0xFF;
        return littleEndian ? (b1 << 8) | b0 : (b0 << 8) | b1;
    }

    private static int readU32(byte[] buf, int offset, boolean littleEndian) {
        int b0 = buf[offset] & 0xFF;
        int b1 = buf[offset + 1] & 0xFF;
        int b2 = buf[offset + 2] & 0xFF;
        int b3 = buf[offset + 3] & 0xFF;
        return littleEndian
                ? (b3 << 24) | (b2 << 16) | (b1 << 8) | b0
                : (b0 << 24) | (b1 << 16) | (b2 << 8) | b3;
    }

    /**
     * Applies the EXIF orientation transform to decoded pixels. Orientation 1
     * (normal) or unknown returns the image unchanged.
     */
    private BufferedImage applyOrientation(BufferedImage image, int orientation) {
        return switch (orientation) {
            case 2 -> flip(image, true, false);   // horizontal flip
            case 3 -> rotate(image, 180);
            case 4 -> flip(image, false, true);   // vertical flip
            case 5 -> transpose(image);
            case 6 -> rotate(image, 90);          // most common: portrait phone shot
            case 7 -> transverse(image);
            case 8 -> rotate(image, 270);
            default -> image;
        };
    }

    private static BufferedImage rotate(BufferedImage src, int degrees) {
        int w = src.getWidth();
        int h = src.getHeight();
        boolean swap = degrees == 90 || degrees == 270;
        BufferedImage out = new BufferedImage(swap ? h : w, swap ? w : h, typeFor(src));
        var g = out.createGraphics();
        switch (degrees) {
            case 90 -> {
                g.translate(out.getWidth(), 0);
                g.rotate(Math.toRadians(90));
            }
            case 180 -> {
                g.translate(out.getWidth(), out.getHeight());
                g.rotate(Math.toRadians(180));
            }
            case 270 -> {
                g.translate(0, out.getHeight());
                g.rotate(Math.toRadians(270));
            }
            default -> throw new IllegalArgumentException("Unsupported rotation: " + degrees);
        }
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    private static BufferedImage flip(BufferedImage src, boolean horizontal, boolean vertical) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), typeFor(src));
        var g = out.createGraphics();
        if (horizontal) {
            g.translate(src.getWidth(), 0);
            g.scale(-1, 1);
        }
        if (vertical) {
            g.translate(0, src.getHeight());
            g.scale(1, -1);
        }
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    /** EXIF 5: transpose (flip horizontally, then rotate 90 CW). */
    private static BufferedImage transpose(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getHeight(), src.getWidth(), typeFor(src));
        var g = out.createGraphics();
        g.translate(src.getHeight(), 0);
        g.rotate(Math.toRadians(90));
        g.scale(1, -1);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    /** EXIF 7: transverse (flip horizontally, then rotate 90 CCW). */
    private static BufferedImage transverse(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getHeight(), src.getWidth(), typeFor(src));
        var g = out.createGraphics();
        g.translate(0, src.getWidth());
        g.rotate(Math.toRadians(-90));
        g.scale(1, -1);
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    // ------------------------------------------------------------------
    // Encoding
    // ------------------------------------------------------------------

    /**
     * JPEG encode at the configured quality. Writing pixels through the writer
     * emits no EXIF block, so location/camera metadata never reaches storage.
     */
    private byte[] encodeJpeg(BufferedImage image) {
        try {
            ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
            ImageWriteParam params = writer.getDefaultWriteParam();
            params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            params.setCompressionQuality(properties.jpegQuality());
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (MemoryCacheImageOutputStream out = new MemoryCacheImageOutputStream(bos)) {
                writer.setOutput(out);
                writer.write(null, new IIOImage(image, null, null), params);
            } finally {
                writer.dispose();
            }
            return bos.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("JPEG encoding failed", e);
        }
    }
}