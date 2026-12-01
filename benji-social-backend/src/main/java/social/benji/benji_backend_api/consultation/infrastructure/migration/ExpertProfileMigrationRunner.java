package social.benji.benji_backend_api.consultation.infrastructure.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.consultation.domain.model.ExpertProfile;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertProfileEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.entity.ExpertSpecialtyLookupEntity;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertProfileJpaRepository;
import social.benji.benji_backend_api.consultation.infrastructure.persistence.repository.ExpertSpecialtyLookupJpaRepository;
import social.benji.benji_backend_api.consultation.repository.ExpertProfileRepository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.migration.expert-profile.enabled", havingValue = "true", matchIfMissing = false)
public class ExpertProfileMigrationRunner implements ApplicationRunner {

    private final ExpertProfileRepository expertProfileRepository;
    private final ExpertProfileJpaRepository expertProfileJpaRepository;
    private final ExpertSpecialtyLookupJpaRepository expertSpecialtyLookupJpaRepository;

    @Override
    public void run(ApplicationArguments args) {
        List<ExpertProfile> sourceProfiles = expertProfileRepository.findAll();
        int scanned = sourceProfiles.size();
        int migrated = 0;
        int skipped = 0;
        int unresolvedSpecialties = 0;

        for (ExpertProfile source : sourceProfiles) {
            UUID userId = parseUserId(source.getUserId(), source.getId());
            if (userId == null) {
                skipped++;
                continue;
            }

            if (expertProfileJpaRepository.existsByUserId(userId)) {
                skipped++;
                continue;
            }

            List<ExpertSpecialtyLookupEntity> resolvedSpecialties = resolveSpecialties(source.getSpecialties());
            int resolvedCount = resolvedSpecialties.size();
            int sourceCount = source.getSpecialties() == null ? 0 : source.getSpecialties().size();
            unresolvedSpecialties += Math.max(0, sourceCount - resolvedCount);

            ExpertProfileEntity target = ExpertProfileEntity.builder()
                    .userId(userId)
                    .verificationStatus(source.getVerificationStatus())
                    .isActive(source.isActive())
                    .bio(source.getBio())
                    .createdAt(toOffsetDateTime(source.getCreatedAt()))
                    .updatedAt(toOffsetDateTime(source.getUpdatedAt()))
                    .version(0L)
                    .build();
            target.getSpecialties().addAll(resolvedSpecialties);

            expertProfileJpaRepository.save(target);
            migrated++;
        }

        log.info(
                "Expert profile migration summary: scanned={}, migrated={}, skipped={}, unresolvedSpecialties={}",
                scanned, migrated, skipped, unresolvedSpecialties);
    }

    private List<ExpertSpecialtyLookupEntity> resolveSpecialties(Set<String> specialtyCodes) {
        if (specialtyCodes == null || specialtyCodes.isEmpty()) {
            return List.of();
        }
        List<ExpertSpecialtyLookupEntity> resolved = new ArrayList<>();
        for (String code : specialtyCodes) {
            if (code == null || code.isBlank()) {
                continue;
            }
            expertSpecialtyLookupJpaRepository.findByCodeIgnoreCase(code.trim())
                    .filter(ExpertSpecialtyLookupEntity::isActive)
                    .ifPresentOrElse(
                            resolved::add,
                            () -> log.warn("Skipping unresolved or inactive specialty code during migration: {}", code));
        }
        return resolved;
    }

    private UUID parseUserId(String userId, String mongoId) {
        if (userId == null || userId.isBlank()) {
            log.warn("Skipping Mongo expert profile {} because userId is null/blank", mongoId);
            return null;
        }
        try {
            return UUID.fromString(userId.trim().toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            log.warn("Skipping ExpertProfile id={} with invalid userId={}", mongoId, userId);
            return null;
        }
    }

    private OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant == null ? OffsetDateTime.now(ZoneOffset.UTC) : instant.atOffset(ZoneOffset.UTC);
    }
}
