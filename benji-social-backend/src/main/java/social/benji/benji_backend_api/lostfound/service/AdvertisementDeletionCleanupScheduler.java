package social.benji.benji_backend_api.lostfound.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementDeletionCleanupEntity;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementDeletionStatus;
import social.benji.benji_backend_api.lostfound.repository.AdvertisementDeletionCleanupRepository;
import social.benji.benji_backend_api.storage.ObjectStorageProperties;
import social.benji.benji_backend_api.storage.ObjectStorage;

import java.util.List;
import java.util.ArrayList;
import java.time.Instant;

@Component
public class AdvertisementDeletionCleanupScheduler {
    private static final Logger log =
            LoggerFactory.getLogger(AdvertisementDeletionCleanupScheduler.class);

    private final AdvertisementDeletionCleanupRepository cleanupRepository;
    private final ObjectStorage objectStorage;
    private final ObjectStorageProperties storageProperties;
    @Value("${benji.lostfound.deletion-processing-stale-ms:1800000}")
    private long processingStaleMs;

    AdvertisementDeletionCleanupScheduler(
            AdvertisementDeletionCleanupRepository cleanupRepository,
            ObjectStorage objectStorage,
            ObjectStorageProperties storageProperties) {
        this.cleanupRepository = cleanupRepository;
        this.objectStorage = objectStorage;
        this.storageProperties = storageProperties;
    }

    //@Scheduled(fixedDelayString = "${benji.lostfound.deletion-cleanup-ms:300000}")
    @Transactional
    public void processPendingDeletionCleanup() {
        List<AdvertisementDeletionCleanupEntity> jobs = new ArrayList<>(
                cleanupRepository.findTop50ByStatusInOrderByCreatedAtAsc(
                        List.of(AdvertisementDeletionStatus.PENDING,
                                AdvertisementDeletionStatus.FAILED)));
        Instant staleBefore = Instant.now().minusMillis(processingStaleMs);
        for (AdvertisementDeletionCleanupEntity staleJob :
                cleanupRepository.findTop50ByStatusAndUpdatedAtBefore(
                        AdvertisementDeletionStatus.PROCESSING, staleBefore)) {
            if (jobs.stream().noneMatch(job ->
                    job.getAdvertisementPublicId().equals(staleJob.getAdvertisementPublicId()))) {
                jobs.add(staleJob);
            }
        }
        for (AdvertisementDeletionCleanupEntity job : jobs) {
            job.setStatus(AdvertisementDeletionStatus.PROCESSING);
            job.setAttemptCount(job.getAttemptCount() + 1);
            job.setUpdatedAt(Instant.now());
            cleanupRepository.save(job);
            try {
                if (job.getImageObjectKeys() != null
                        && !job.getImageObjectKeys().isBlank()) {
                    for (String objectKey : job.getImageObjectKeys().split("\\n")) {
                        if (!objectKey.isBlank()) {
                            objectStorage.delete(storageProperties.bucketName(), objectKey);
                        }
                    }
                }
                cleanupRepository.delete(job);
            } catch (RuntimeException e) {
                job.setStatus(AdvertisementDeletionStatus.FAILED);
                job.setLastError(e.getMessage() == null ? "Deletion cleanup failed" : e.getMessage());
                job.setUpdatedAt(Instant.now());
                cleanupRepository.save(job);
                log.warn("Advertisement deletion file cleanup failed for {}",
                        job.getAdvertisementPublicId(), e);
            }
        }
    }
}
