package social.benji.benji_backend_api.consultation.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertProfileEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpertProfileJpaRepository extends JpaRepository<ExpertProfileEntity, UUID> {

    Optional<ExpertProfileEntity> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<ExpertProfileEntity> findByIsActiveTrue();

    List<ExpertProfileEntity> findByVerificationStatus(ExpertVerificationStatus status);

    List<ExpertProfileEntity> findDistinctBySpecialties_CodeIgnoreCase(String code);
}
