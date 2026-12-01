package social.benji.benji_backend_api.pet.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import social.benji.benji_backend_api.pet.domain.PetLifeRecordEntry;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

public interface PetLifeRecordEntryRepository extends JpaRepository<PetLifeRecordEntry, UUID> {

    Page<PetLifeRecordEntry> findByPetId(UUID petId, Pageable pageable);

    Page<PetLifeRecordEntry> findByPetIdAndEventType(UUID petId,
            PetLifeRecordEventType eventType, Pageable pageable);

    Page<PetLifeRecordEntry> findByPetIdAndOccurredAtBetween(UUID petId,
            Instant from, Instant to, Pageable pageable);

    Page<PetLifeRecordEntry> findByPetIdAndEventTypeAndOccurredAtBetween(UUID petId,
            PetLifeRecordEventType eventType, Instant from, Instant to, Pageable pageable);

    Optional<PetLifeRecordEntry> findByIdAndPetId(UUID id, UUID petId);

    List<PetLifeRecordEntry> findByPetId(UUID petId);

    List<PetLifeRecordEntry> findByPetIdAndEventType(UUID petId,
            PetLifeRecordEventType eventType);

    List<PetLifeRecordEntry> findByPetIdAndOccurredAtBetween(UUID petId,
            Instant from, Instant to);

    List<PetLifeRecordEntry> findByPetIdAndEventTypeAndOccurredAtBetween(UUID petId,
            PetLifeRecordEventType eventType, Instant from, Instant to);
}
