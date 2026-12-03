package social.benji.benji_backend_api.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import social.benji.benji_backend_api.careplan.application.impl.CarePlanServiceImpl;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlan;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlanItem;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.CarePlanStatus;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.CarePlanRepository;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.PetCarePlanItemRepository;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.PetCarePlanRepository;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DataJpaTest(properties = {
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Testcontainers(disabledWithoutDocker = true)
class CarePlanActivationIntegrationTest {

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
    private CarePlanRepository carePlanRepository;
    @Autowired
    private PetCarePlanRepository petCarePlanRepository;
    @Autowired
    private PetCarePlanItemRepository petCarePlanItemRepository;
    @Autowired
    private ReminderRepository reminderRepository;

    @Test
    void activationPersistsPlanLinkAndRecurringReminder() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        CarePlan plan = new CarePlan();
        plan.setId(UUID.randomUUID());
        plan.setName("Integration plan");
        plan.setSpecies(PetSpecies.DOG);
        plan.setAgeGroup(AgeGroup.ADULT);
        plan.setActive(true);
        CarePlanItem item = new CarePlanItem();
        item.setId(UUID.randomUUID());
        item.setType(ReminderType.MEDICATION);
        item.setTitle("Heartworm pill");
        item.setIntervalValue(30);
        item.setIntervalUnit(IntervalUnit.DAYS);
        plan.addItem(item);
        plan = carePlanRepository.save(plan);

        PetService petService = mock(PetService.class);
        CarePlanServiceImpl service = new CarePlanServiceImpl(
                carePlanRepository, petCarePlanRepository, petCarePlanItemRepository,
                petService, reminderRepository);

        var response = service.activateCarePlan(petId, plan.getId(), ownerId);

        assertThat(response.status()).isEqualTo(CarePlanStatus.ACTIVE);
        assertThat(petCarePlanRepository.findByPetIdOrderByActivatedAtDesc(petId)).hasSize(1);
        assertThat(petCarePlanItemRepository.findByPetCarePlanId(response.id())).hasSize(1);
        assertThat(reminderRepository.findByOwnerIdOrderByNextDueAtAsc(ownerId))
                .singleElement()
                .satisfies(reminder -> {
                    assertThat(reminder.getSourceType()).isEqualTo(ReminderSourceType.CARE_PLAN);
                    assertThat(reminder.getStatus()).isEqualTo(ReminderStatus.ACTIVE);
                    assertThat(reminder.isRecurring()).isTrue();
                    assertThat(reminder.getIntervalValue()).isEqualTo(30);
                });
    }
}
