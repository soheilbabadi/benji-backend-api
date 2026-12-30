package social.benji.benji_backend_api.pet.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import social.benji.benji_backend_api.pet.valueobject.PetSpecies;

/**
 * Lookup row for dog/cat breeds. MIXED and UNKNOWN are seeded special rows so
 * the pet form always has an honest option without nullable-column semantics.
 */
@Entity
@Audited
@Table(name = "breeds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Breed {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "species", nullable = false, length = 20)
    private PetSpecies species;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "is_mixed", nullable = false)
    @Builder.Default
    private boolean mixed = false;

    @Column(name = "is_unknown", nullable = false)
    @Builder.Default
    private boolean unknown = false;

    // Descriptive attributes from the breed source data. All nullable: the MIXED
    // and UNKNOWN sentinel rows, and any breed absent from the source, have none.

    /** Group name, e.g. "Non-Sporting Group". */
    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "demeanor_category", length = 50)
    private String demeanorCategory;

    /** 0.0–1.0. */
    @Column(name = "demeanor_value", precision = 3, scale = 2)
    private BigDecimal demeanorValue;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "energy_level_category", length = 50)
    private String energyLevelCategory;

    /** 0.0–1.0. */
    @Column(name = "energy_level_value", precision = 3, scale = 2)
    private BigDecimal energyLevelValue;

    @Column(name = "grooming_frequency_category", length = 50)
    private String groomingFrequencyCategory;

    /** 0.0–1.0. */
    @Column(name = "grooming_frequency_value", precision = 3, scale = 2)
    private BigDecimal groomingFrequencyValue;

    /** Years. */
    @Column(name = "max_expectancy")
    private Integer maxExpectancy;

    /** Centimetres. */
    @Column(name = "max_height", precision = 6, scale = 2)
    private BigDecimal maxHeight;

    /** Kilograms. */
    @Column(name = "max_weight", precision = 6, scale = 2)
    private BigDecimal maxWeight;

    /** Years. */
    @Column(name = "min_expectancy")
    private Integer minExpectancy;

    /** Centimetres. */
    @Column(name = "min_height", precision = 6, scale = 2)
    private BigDecimal minHeight;

    /** Kilograms. */
    @Column(name = "min_weight", precision = 6, scale = 2)
    private BigDecimal minWeight;

    /** Popularity rank. */
    @Column(name = "popularity")
    private Integer popularity;

    @Column(name = "shedding_category", length = 50)
    private String sheddingCategory;

    /** 0.0–1.0. */
    @Column(name = "shedding_value", precision = 3, scale = 2)
    private BigDecimal sheddingValue;

    /** Comma-separated trait list. */
    @Column(name = "temperament", length = 500)
    private String temperament;

    @Column(name = "trainability_category", length = 50)
    private String trainabilityCategory;

    /** 0.0–1.0. */
    @Column(name = "trainability_value", precision = 3, scale = 2)
    private BigDecimal trainabilityValue;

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
