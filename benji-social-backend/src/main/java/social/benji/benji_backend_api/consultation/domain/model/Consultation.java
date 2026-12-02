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
 * Enforces business rules for state transitions and data integrity.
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

    @org.springframework.data.annotation.PersistenceCreator
    public Consultation(String id, String ownerId, String petId, ConsultationCategory category,
                        String subject, String question, ConsultationStatus status, BigDecimal price,
                        boolean emergencyDisclaimerAccepted, String assignedExpertId,
                        Instant createdAt, Instant updatedAt, Instant closedAt, Instant answeredAt,
                        long version, Set<PetDataType> sharedPetDataTypes,
                        List<String> attachmentIds, ConsultationAnswer answer, String publicId) {
        this.id = id;
        this.ownerId = ownerId;
        this.petId = petId;
        this.category = category;
        this.subject = subject;
        this.question = question;
        this.status = status;
        this.price = price;
        this.emergencyDisclaimerAccepted = emergencyDisclaimerAccepted;
        this.assignedExpertId = assignedExpertId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.closedAt = closedAt;
        this.answeredAt = answeredAt;
        this.version = version;
        this.sharedPetDataTypes = sharedPetDataTypes;
        this.attachmentIds = attachmentIds;
        this.answer = answer;
        this.publicId = publicId == null ? UUID.randomUUID().toString() : publicId;
    }

    public String getPublicId() {
        if (publicId == null) {
            publicId = UUID.randomUUID().toString();
        }
        return publicId;
    }

    public boolean hasPublicId() {
        return publicId != null;
    }

    // Valid state transitions map
    private static final Map<ConsultationStatus, Set<ConsultationStatus>> VALID_TRANSITIONS = new HashMap<>();

    static {
        VALID_TRANSITIONS.put(ConsultationStatus.DRAFT, Set.of(ConsultationStatus.PAYMENT_PENDING, ConsultationStatus.CANCELLED));
        VALID_TRANSITIONS.put(ConsultationStatus.PAYMENT_PENDING, Set.of(ConsultationStatus.SUBMITTED, ConsultationStatus.PAYMENT_FAILED, ConsultationStatus.CANCELLED));
        VALID_TRANSITIONS.put(ConsultationStatus.SUBMITTED, Set.of(ConsultationStatus.UNDER_REVIEW, ConsultationStatus.CANCELLED));
        VALID_TRANSITIONS.put(ConsultationStatus.UNDER_REVIEW, Set.of(ConsultationStatus.WAITING_FOR_USER, ConsultationStatus.ANSWERED, ConsultationStatus.CLOSED));
        VALID_TRANSITIONS.put(ConsultationStatus.WAITING_FOR_USER, Set.of(ConsultationStatus.UNDER_REVIEW, ConsultationStatus.CANCELLED));
        VALID_TRANSITIONS.put(ConsultationStatus.ANSWERED, Set.of(ConsultationStatus.CLOSED));
        VALID_TRANSITIONS.put(ConsultationStatus.CLOSED, Set.of());
        VALID_TRANSITIONS.put(ConsultationStatus.CANCELLED, Set.of());
        VALID_TRANSITIONS.put(ConsultationStatus.PAYMENT_FAILED, Set.of(ConsultationStatus.PAYMENT_PENDING, ConsultationStatus.CANCELLED));
    }
}
