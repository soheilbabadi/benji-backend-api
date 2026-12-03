package social.benji.benji_backend_api.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import social.benji.benji_backend_api.checkin.api.dto.CreateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.api.dto.CreateSymptomRequest;
import social.benji.benji_backend_api.checkin.application.impl.SymptomLifeRecordCreator;
import social.benji.benji_backend_api.checkin.application.impl.DailyCheckInServiceImpl;
import social.benji.benji_backend_api.checkin.application.impl.SymptomServiceImpl;
import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.SymptomRepository;
import social.benji.benji_backend_api.pet.service.PetService;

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
class CheckInSymptomIntegrationTest {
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
    private DailyCheckInRepository dailyCheckInRepository;
    @Autowired
    private SymptomRepository symptomRepository;

    @Test
    void checkInAndSevereSymptomPersistAndCheckInDeleteLeavesSymptom() {
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        PetService petService = mock(PetService.class);
        SymptomLifeRecordCreator lifeRecordCreator = mock(SymptomLifeRecordCreator.class);

        DailyCheckInServiceImpl dailyService =
                new DailyCheckInServiceImpl(dailyCheckInRepository, petService);
        SymptomServiceImpl symptomService = new SymptomServiceImpl(
                symptomRepository, dailyCheckInRepository, petService, lifeRecordCreator);

        var checkIn = dailyService.createToday(petId,
                new CreateDailyCheckInRequest(AppetiteLevel.NORMAL, EnergyLevel.GOOD,
                        WaterIntakeLevel.NORMAL, "Normal"), ownerId);
        var symptom = symptomService.create(petId,
                new CreateSymptomRequest(checkIn.id(), SymptomType.VOMITING,
                        SymptomSeverity.SEVERE, "After meal",
                        OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(10)),
                ownerId);

        assertThat(dailyCheckInRepository.findById(checkIn.id())).isPresent();
        assertThat(symptomRepository.findById(symptom.id())).isPresent();
        assertThat(symptomRepository.findByPetIdAndCheckInId(petId, checkIn.id()))
                .extracting(value -> value.getId()).containsExactly(symptom.id());

        dailyService.delete(petId, checkIn.id(), ownerId);

        assertThat(dailyCheckInRepository.findById(checkIn.id())).isEmpty();
        assertThat(symptomRepository.findById(symptom.id())).isPresent();
        assertThat(symptomRepository.findById(symptom.id()).orElseThrow().getCheckInId())
                .isEqualTo(checkIn.id());
    }
}
