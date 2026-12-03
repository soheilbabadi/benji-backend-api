package social.benji.benji_backend_api.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import social.benji.benji_backend_api.pet.repository.PetRepository;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.weight.api.dto.CreateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.application.impl.WeightLifeRecordCreator;
import social.benji.benji_backend_api.weight.application.impl.WeightMeasurementServiceImpl;
import social.benji.benji_backend_api.weight.infrastructure.persistence.repository.WeightMeasurementRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DataJpaTest(properties = {
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Testcontainers(disabledWithoutDocker = true)
class WeightSnapshotIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    private WeightMeasurementRepository repository;

    @Test
    void latestMeasurementPersistsAndCanBeQueriedByTimeRange() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        OffsetDateTime measuredAt = OffsetDateTime.now(ZoneOffset.UTC).minusHours(2);
        PetService petService = mock(PetService.class);
        PetRepository petRepository = mock(PetRepository.class);
        WeightLifeRecordCreator lifeRecordCreator = mock(WeightLifeRecordCreator.class);
        WeightMeasurementServiceImpl service = new WeightMeasurementServiceImpl(
                repository, petService, petRepository, lifeRecordCreator);

        var first = service.create(petId,
                new CreateWeightMeasurementRequest(new BigDecimal("10.25"), measuredAt, "first"), ownerId);
        var latest = service.create(petId,
                new CreateWeightMeasurementRequest(new BigDecimal("11.00"),
                        measuredAt.plusHours(1), "latest"), ownerId);

        assertThat(first.weightKg()).isEqualByComparingTo("10.25");
        assertThat(latest.weightKg()).isEqualByComparingTo("11.00");
        assertThat(repository.findTopByPetIdOrderByMeasuredAtDesc(petId))
                .get()
                .extracting(measurement -> measurement.getWeightKg())
                .isEqualTo(new BigDecimal("11.00"));
        assertThat(repository.findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(
                petId, measuredAt.minusMinutes(1), measuredAt.plusHours(2))).hasSize(2);
    }
}
