package social.benji.benji_backend_api.lostfound.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementStatus;
import social.benji.benji_backend_api.lostfound.domain.LostFoundAdvertisementEntity;
import social.benji.benji_backend_api.lostfound.repository.LostFoundAdvertisementRepository;

import java.time.Instant;
import java.util.List;

/** PUBLISHED advertisements expire after exactly 30 x 24 UTC hours. */
@Component
class AdvertisementExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(AdvertisementExpiryScheduler.class);

    private final LostFoundAdvertisementRepository advertisements;
    private final AdvertisementLifecycleService lifecycle;

    AdvertisementExpiryScheduler(LostFoundAdvertisementRepository advertisements,
                                 AdvertisementLifecycleService lifecycle) {
        this.advertisements = advertisements;
        this.lifecycle = lifecycle;
    }

    //@Scheduled(fixedDelayString = "${benji.lostfound.expiry-scan-ms:3600000}")
    @Transactional
    public void expireDueAdvertisements() {
        Instant now = Instant.now();
        List<LostFoundAdvertisementEntity> due =
                advertisements.findByStatusAndExpiresAtBefore(AdvertisementStatus.PUBLISHED, now);
        for (LostFoundAdvertisementEntity ad : due) {
            lifecycle.expireIfDue(ad, now); // re-checks status/expiry so concurrent resolves win safely
        }
        if (!due.isEmpty()) {
            advertisements.saveAll(due);
            log.info("Expired {} lost&found advertisements", due.size());
        }
    }
}
