package social.benji.benji_backend_api.consultation.story;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.infrastructure.migration.ConsultationPublicIdBackfillRunner;
import social.benji.benji_backend_api.consultation.repository.ConsultationRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataMongoTest
@Testcontainers(disabledWithoutDocker = true)
class Story2PublicIdBackfillIntegrationTest {

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
        registry.add("spring.data.mongodb.auto-index-creation", () -> "true");
    }

    @Autowired
    private ConsultationRepository consultationRepository;
    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void backfillAssignsUuidPublicIdAndIsIdempotent() {
        Document legacy = new Document("ownerId", "owner-1")
                .append("petId", "pet-1")
                .append("status", ConsultationStatus.DRAFT.name());
        mongoTemplate.getCollection("consultations").insertOne(legacy);
        String mongoId = legacy.getObjectId("_id").toHexString();

        ConsultationPublicIdBackfillRunner runner = new ConsultationPublicIdBackfillRunner(consultationRepository);
        runner.run(new DefaultApplicationArguments(new String[0]));

        Consultation updated = consultationRepository.findById(mongoId).orElseThrow();
        assertNotNull(updated.getPublicId());
        assertDoesNotThrow(() -> UUID.fromString(updated.getPublicId()));

        String firstPublicId = updated.getPublicId();
        runner.run(new DefaultApplicationArguments(new String[0]));
        Consultation rerun = consultationRepository.findById(mongoId).orElseThrow();
        assertEquals(firstPublicId, rerun.getPublicId());
    }

    @Test
    void uniquePublicIdIndexPreventsDuplicates() {
        String duplicatePublicId = UUID.randomUUID().toString();
        Consultation first = Consultation.builder()
                .publicId(duplicatePublicId)
                .ownerId("owner-a")
                .status(ConsultationStatus.DRAFT)
                .build();
        Consultation second = Consultation.builder()
                .publicId(duplicatePublicId)
                .ownerId("owner-b")
                .status(ConsultationStatus.DRAFT)
                .build();

        consultationRepository.save(first);
        assertThrows(DuplicateKeyException.class, () -> consultationRepository.save(second));
    }
}
