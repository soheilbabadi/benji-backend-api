package social.benji.benji_backend_api.careplan.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.careplan.domain.entity.PetCarePlanItem;

import java.util.List;
import java.util.UUID;

public interface PetCarePlanItemRepository extends JpaRepository<PetCarePlanItem, UUID> {

    List<PetCarePlanItem> findByPetCarePlanId(UUID petCarePlanId);
}
