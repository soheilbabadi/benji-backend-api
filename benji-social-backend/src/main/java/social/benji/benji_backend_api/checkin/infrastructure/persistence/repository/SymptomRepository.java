package social.benji.benji_backend_api.checkin.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SymptomRepository extends JpaRepository<Symptom, UUID> {

    List<Symptom> findByPetIdOrderByRecordedAtDesc(UUID petId);

    Page<Symptom> findByPetIdOrderByRecordedAtDesc(UUID petId, Pageable pageable);

    List<Symptom> findByPetIdAndTypeOrderByRecordedAtDesc(UUID petId, SymptomType type);

    Page<Symptom> findByPetIdAndTypeOrderByRecordedAtDesc(
            UUID petId,
            SymptomType type,
            Pageable pageable
    );

    List<Symptom> findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(
            UUID petId,
            OffsetDateTime from,
            OffsetDateTime to
    );

    List<Symptom> findByPetIdAndCheckInId(UUID petId, UUID checkInId);

    Optional<Symptom> findByIdAndOwnerId(UUID id, UUID ownerId);

    long countByPetIdAndTypeAndRecordedAtBetween(
            UUID petId,
            SymptomType type,
            OffsetDateTime from,
            OffsetDateTime to
    );
}
