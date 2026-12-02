package social.benji.benji_backend_api.careplan.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.careplan.domain.entity.PetCarePlan;
import social.benji.benji_backend_api.careplan.domain.valueobject.CarePlanStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PetCarePlanRepository extends JpaRepository<PetCarePlan, UUID> {

    List<PetCarePlan> findByPetIdAndStatusOrderByActivatedAtDesc(
            UUID petId,
            CarePlanStatus status
    );

    List<PetCarePlan> findByPetIdOrderByActivatedAtDesc(UUID petId);

    Optional<PetCarePlan> findByPetIdAndCarePlanIdAndStatus(
            UUID petId,
            UUID carePlanId,
            CarePlanStatus status
    );

    Optional<PetCarePlan> findByIdAndOwnerId(UUID id, UUID ownerId);
}
