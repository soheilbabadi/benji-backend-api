package social.benji.benji_backend_api.consultation.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertSpecialtyLookupEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpertSpecialtyLookupJpaRepository extends JpaRepository<ExpertSpecialtyLookupEntity, UUID> {

    Optional<ExpertSpecialtyLookupEntity> findByCode(String code);

    Optional<ExpertSpecialtyLookupEntity> findByCodeIgnoreCase(String code);

    List<ExpertSpecialtyLookupEntity> findByIsActiveTrue();
}
