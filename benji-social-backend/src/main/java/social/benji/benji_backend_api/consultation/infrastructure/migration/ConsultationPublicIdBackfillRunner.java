package social.benji.benji_backend_api.consultation.infrastructure.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;

import java.util.List;
import java.util.UUID;

@Component
@ConditionalOnProperty(
        name = "app.migration.consultation-public-id.enabled",
        havingValue = "true",
        matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class ConsultationPublicIdBackfillRunner implements ApplicationRunner {

    private final ConsultationRepository consultationRepository;

    @Override
    public void run(ApplicationArguments args) {
        List<Consultation> consultations = consultationRepository.findByPublicIdIsNull();
        int totalScanned = consultations.size();

        if (totalScanned == 0) {
            log.info("Consultation publicId backfill: total scanned={}, total updated=0",
                    totalScanned);
            return;
        }

        int totalUpdated = 0;
        for (Consultation consultation : consultations) {
            if (!consultation.hasPublicId()) {
                consultation.setPublicId(UUID.randomUUID().toString());
                consultationRepository.save(consultation);
                totalUpdated++;
            }
        }

        log.info("Consultation publicId backfill: total scanned={}, total updated={}",
                totalScanned, totalUpdated);
    }
}
