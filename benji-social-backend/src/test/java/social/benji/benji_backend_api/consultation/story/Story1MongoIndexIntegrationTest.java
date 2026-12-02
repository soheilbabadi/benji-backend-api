package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import social.benji.benji_backend_api.consultation.domain.model.Consultation;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAnswer;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationAttachment;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationMessage;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationPayment;
import social.benji.benji_backend_api.consultation.domain.model.ConsultationSharedPetData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataMongoTest
@Testcontainers(disabledWithoutDocker = true)
class Story1MongoIndexIntegrationTest {

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
        registry.add("spring.data.mongodb.auto-index-creation", () -> "true");
    }

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void consultationIndexes_existForOwnerAssignedExpertStatusAndPublicIdUnique() {
        List<IndexInfo> indexes = mongoTemplate.indexOps(Consultation.class).getIndexInfo();

        assertTrue(hasIndexedField(indexes, "ownerId"));
        assertTrue(hasIndexedField(indexes, "assignedExpertId"));
        assertTrue(hasIndexedField(indexes, "status"));
        assertTrue(hasUniqueIndexedField(indexes, "publicId"));
    }

    @Test
    void relatedCollections_haveConsultationIdIndexes() {
        assertTrue(hasIndexedField(mongoTemplate.indexOps(ConsultationPayment.class).getIndexInfo(), "consultationId"));
        assertTrue(hasIndexedField(mongoTemplate.indexOps(ConsultationMessage.class).getIndexInfo(), "consultationId"));
        assertTrue(hasIndexedField(mongoTemplate.indexOps(ConsultationAnswer.class).getIndexInfo(), "consultationId"));
        assertTrue(hasIndexedField(mongoTemplate.indexOps(ConsultationAttachment.class).getIndexInfo(), "consultationId"));
        assertTrue(hasIndexedField(mongoTemplate.indexOps(ConsultationSharedPetData.class).getIndexInfo(), "consultationId"));
    }

    private boolean hasIndexedField(List<IndexInfo> indexes, String field) {
        return indexes.stream()
                .anyMatch(index -> index.getIndexFields().stream()
                        .anyMatch(indexField -> field.equals(indexField.getKey())));
    }

    private boolean hasUniqueIndexedField(List<IndexInfo> indexes, String field) {
        return indexes.stream()
                .filter(IndexInfo::isUnique)
                .anyMatch(index -> index.getIndexFields().stream()
                        .anyMatch(indexField -> field.equals(indexField.getKey())));
    }
}
