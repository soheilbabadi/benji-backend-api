package social.benji.benji_backend_api.careplan.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlan;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;

import java.util.List;
import java.util.UUID;

public interface CarePlanRepository extends JpaRepository<CarePlan, UUID> {

    List<CarePlan> findByIsActiveTrueOrderByNameAsc();

    List<CarePlan> findByIsActiveTrueAndSpeciesInOrderByNameAsc(List<PetSpecies> species);

    List<CarePlan> findByIsActiveTrueAndSpeciesInAndAgeGroupInOrderByNameAsc(
            List<PetSpecies> species,
            List<AgeGroup> ageGroups
    );
}
