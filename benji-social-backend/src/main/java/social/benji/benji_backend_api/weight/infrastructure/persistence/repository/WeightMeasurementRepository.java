package social.benji.benji_backend_api.weight.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.weight.domain.entity.WeightMeasurement;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WeightMeasurementRepository extends JpaRepository<WeightMeasurement, UUID> {

    List<WeightMeasurement> findByPetIdOrderByMeasuredAtDesc(UUID petId);

    Page<WeightMeasurement> findByPetIdOrderByMeasuredAtDesc(UUID petId, Pageable pageable);

    Optional<WeightMeasurement> findByIdAndOwnerId(UUID id, UUID ownerId);

    Optional<WeightMeasurement> findTopByPetIdOrderByMeasuredAtDesc(UUID petId);

    List<WeightMeasurement> findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(
            UUID petId,
            OffsetDateTime from,
            OffsetDateTime to
    );

    boolean existsByPetIdAndMeasuredAt(UUID petId, OffsetDateTime measuredAt);
}
