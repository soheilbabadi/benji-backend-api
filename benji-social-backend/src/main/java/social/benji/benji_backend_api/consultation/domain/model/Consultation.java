package social.benji.benji_backend_api.consultation.domain.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import social.benji.benji_backend_api.consultation.domain.valueobject.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

/**
 * Consultation aggregate root.
 * Represents a consultation request from a pet owner to an expert.
 *
 * Plain MongoDB persistence document: properties only. All behavior (state transitions,
 * publicId assignment) lives in
 * {@link social.benji.benji_backend_api.consultation.service.ConsultationLifecycleService}.
 */
@Document(collection = "consultations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultation {

    /** External cross-store identifier; MongoDB ObjectId remains an internal storage identifier. */
    @Indexed(unique = true)
    private String publicId;

    @Id
    private String id;
    @Indexed
    private String ownerId;
    private String petId;
    private ConsultationCategory category;
    private String subject;
    private String question;
    @Indexed
    private ConsultationStatus status;
    private BigDecimal price;
    private boolean emergencyDisclaimerAccepted;
    /**
     * ExpertProfileEntity.id (Postgres UUID, stored as String). NOT the expert's userId.
     * To resolve the expert user, use ExpertProfileJpaRepository.findById(UUID.fromString(assignedExpertId)).map(ExpertProfileEntity::getUserId).
     */
    @Indexed
    private String assignedExpertId;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant closedAt;
    private Instant answeredAt;
    @Version
    private long version;

    private Set<PetDataType> sharedPetDataTypes;
    private List<String> attachmentIds;
    private ConsultationAnswer answer;
}
