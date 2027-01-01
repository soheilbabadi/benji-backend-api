package social.benji.benji_backend_api.pet.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.valueobject.PetStatus;

public interface PetRepository extends JpaRepository<Pet, UUID> {

    List<Pet> findByOwnerIdAndStatusOrderByCreatedAtDesc(UUID ownerId, PetStatus status);

    List<Pet> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

    /**
     * Ownership scoping happens inside the query itself so a pet belonging to
     * another user is indistinguishable from a nonexistent one (no id
     * enumeration).
     */
    Optional<Pet> findByIdAndOwnerId(UUID id, UUID ownerId);

    /**
     * Same ownership-scoped lookup with a pessimistic write lock. Used by the pet
     * LOST lifecycle integration: locking the pet row serializes concurrent
     * markLost/markRecovered transitions before the Lost &amp; Found advertisement
     * existence check runs, so repeated/concurrent requests cannot create
     * duplicate advertisements.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pet p where p.id = :id and p.ownerId = :ownerId")
    Optional<Pet> findByIdAndOwnerIdForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);
}
