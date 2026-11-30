package social.benji.benji_backend_api.pet.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import social.benji.benji_backend_api.pet.domain.PetLifeRecordEntry;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

public interface PetLifeRecordEntryRepository extends JpaRepository<PetLifeRecordEntry, UUID> {

    Optional<PetLifeRecordEntry> findByIdAndPetId(UUID id, UUID petId);

    @Query("""
            select entry from PetLifeRecordEntry entry
            where entry.petId = :petId
              and (:eventType is null or entry.eventType = :eventType)
              and (:from is null or entry.occurredAt >= :from)
              and (:to is null or entry.occurredAt <= :to)
            """)
    Page<PetLifeRecordEntry> search(@Param("petId") UUID petId,
                                    @Param("eventType") PetLifeRecordEventType eventType,
                                    @Param("from") Instant from,
                                    @Param("to") Instant to,
                                    Pageable pageable);

    java.util.List<PetLifeRecordEntry> findByPetId(UUID petId);
}
