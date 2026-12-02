package social.benji.benji_backend_api.consultation.infrastructure.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.migration.consultation-assigned-expert.enabled",
        havingValue = "true",
        matchIfMissing = false)
public class ConsultationAssignedExpertBackfillRunner implements ApplicationRunner {

    private final ConsultationRepository consultationRepository;
    private final ExpertProfileJpaRepository expertProfileJpaRepository;

    @Override
    public void run(ApplicationArguments args) {
        List<Consultation> consultations = consultationRepository.findAll();
        int scanned = 0;
        int migrated = 0;
        int skippedAlreadyMigrated = 0;
        int skippedUnresolved = 0;

        for (Consultation consultation : consultations) {
            String assignedExpertId = consultation.getAssignedExpertId();
            if (assignedExpertId == null || assignedExpertId.isBlank()) {
                continue;
            }
            scanned++;

            UUID assignedExpertUuid;
            try {
                assignedExpertUuid = UUID.fromString(assignedExpertId);
            } catch (IllegalArgumentException ex) {
                log.warn(
                        "Skipping consultation publicId={} mongoId={} with unresolved assignedExpertId={}",
                        consultation.getPublicId(),
                        consultation.getId(),
                        assignedExpertId);
                skippedUnresolved++;
                continue;
            }

            var expertProfileByUserId = expertProfileJpaRepository.findByUserId(assignedExpertUuid);
            if (expertProfileByUserId.isPresent()) {
                consultation.setAssignedExpertId(expertProfileByUserId.get().getId().toString());
                consultationRepository.save(consultation);
                migrated++;
                continue;
            }

            if (expertProfileJpaRepository.findById(assignedExpertUuid).isPresent()) {
                skippedAlreadyMigrated++;
                continue;
            }

            log.warn(
                    "Skipping consultation publicId={} mongoId={} with unresolved assignedExpertId={}",
                    consultation.getPublicId(),
                    consultation.getId(),
                    assignedExpertId);
            skippedUnresolved++;
        }

        log.info(
                "Consultation assignedExpertId backfill summary: scanned={}, migrated={}, skipped-already-migrated={}, skipped-unresolved={}",
                scanned, migrated, skippedAlreadyMigrated, skippedUnresolved);
    }
}
