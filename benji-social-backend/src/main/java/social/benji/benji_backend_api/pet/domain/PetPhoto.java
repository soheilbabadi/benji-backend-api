package social.benji.benji_backend_api.pet.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * Metadata row for a pet photo stored in object storage. Only the object key and basic
 * attributes live here; binary content never touches PostgreSQL.
 */
@Entity
@Audited
@Table(name = "pet_photos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetPhoto {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "pet_id", nullable = false, updatable = false)
    private UUID petId;

    /**
     * Backend-generated object key, e.g. pets/{petId}/photos/{uuid}.jpg. When
     * the keep-original policy is on this is the untouched upload; otherwise
     * it is the processed full-size (capped) variant.
     */
    @Column(name = "object_key", nullable = false, unique = true, length = 255)
    private String objectKey;

    /** Object key of the standard (default served) variant, e.g. ...-{uuid}-std.jpg */
    @Column(name = "standard_object_key", length = 255)
    private String standardObjectKey;

    /** Object key of the thumbnail variant, e.g. ...-{uuid}-thumb.jpg */
    @Column(name = "thumbnail_object_key", length = 255)
    private String thumbnailObjectKey;

    @Column(name = "content_type", nullable = false, length = 50)
    private String contentType;

    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = Instant.now();
    }
}
