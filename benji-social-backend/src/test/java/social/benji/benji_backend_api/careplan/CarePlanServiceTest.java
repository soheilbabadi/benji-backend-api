package social.benji.benji_backend_api.careplan;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import social.benji.benji_backend_api.careplan.api.dto.CreateCarePlanItemRequest;
import social.benji.benji_backend_api.careplan.api.dto.CreateCarePlanRequest;
import social.benji.benji_backend_api.careplan.api.dto.PetCarePlanResponse;
import social.benji.benji_backend_api.careplan.application.impl.CarePlanServiceImpl;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlan;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlanItem;
import social.benji.benji_backend_api.careplan.domain.entity.PetCarePlan;
import social.benji.benji_backend_api.careplan.domain.entity.PetCarePlanItem;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.CarePlanStatus;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.CarePlanRepository;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.PetCarePlanItemRepository;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.PetCarePlanRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CarePlanServiceTest {
    private CarePlanRepository carePlanRepository;
    private PetCarePlanRepository petCarePlanRepository;
    private PetCarePlanItemRepository petCarePlanItemRepository;
    private PetService petService;
    private ReminderRepository reminderRepository;
    private CarePlanServiceImpl service;

    @BeforeEach
    void setUp() {
        carePlanRepository = mock(CarePlanRepository.class);
        petCarePlanRepository = mock(PetCarePlanRepository.class);
        petCarePlanItemRepository = mock(PetCarePlanItemRepository.class);
        petService = mock(PetService.class);
        reminderRepository = mock(ReminderRepository.class);
        service = new CarePlanServiceImpl(carePlanRepository, petCarePlanRepository,
                petCarePlanItemRepository, petService, reminderRepository);
    }

    @Test
    void createTemplateAssignsSortedItemsAndSaves() {
        CreateCarePlanRequest request = new CreateCarePlanRequest("Dog plan", "Routine",
                PetSpecies.DOG, AgeGroup.ADULT, List.of(
                new CreateCarePlanItemRequest(ReminderType.VACCINATION, "Vaccination", null, 365, IntervalUnit.DAYS),
                new CreateCarePlanItemRequest(ReminderType.WEIGHT_CHECK, "Weight", null, 30, IntervalUnit.DAYS)));
        when(carePlanRepository.save(any(CarePlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createTemplate(request);

        assertThat(response.name()).isEqualTo("Dog plan");
        assertThat(response.items()).extracting(item -> item.sortOrder()).containsExactly(0, 1);
        verify(carePlanRepository).save(any(CarePlan.class));
    }

    @Test
    void activateCreatesPetPlanAndCarePlanReminders() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        CarePlan plan = template(PetSpecies.DOG, AgeGroup.ADULT);
        when(carePlanRepository.findById(plan.getId())).thenReturn(Optional.of(plan));
        when(petCarePlanRepository.findByPetIdAndCarePlanIdAndStatus(
                petId, plan.getId(), CarePlanStatus.ACTIVE)).thenReturn(Optional.empty());
        when(petCarePlanRepository.save(any(PetCarePlan.class))).thenAnswer(invocation -> {
            PetCarePlan saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(reminderRepository.save(any(Reminder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(petCarePlanItemRepository.save(any(PetCarePlanItem.class))).thenAnswer(invocation -> {
            PetCarePlanItem saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });

        PetCarePlanResponse response = service.activateCarePlan(petId, plan.getId(), ownerId);

        assertThat(response.petId()).isEqualTo(petId);
        assertThat(response.status()).isEqualTo(CarePlanStatus.ACTIVE);
        verify(petService).requireOwnedPet(petId, ownerId);
        verify(reminderRepository, times(plan.getItems().size() * 2)).save(argThat(reminder ->
                reminder.getSourceType() == ReminderSourceType.CARE_PLAN
                        && reminder.isRecurring()
                        && reminder.getOwnerId().equals(ownerId)));
        verify(petCarePlanItemRepository, times(plan.getItems().size())).save(any());
    }

    @Test
    void activateRejectsInactiveOrDuplicatePlan() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        CarePlan inactive = template(PetSpecies.DOG, AgeGroup.ADULT);
        inactive.setActive(false);
        when(carePlanRepository.findById(inactive.getId())).thenReturn(Optional.of(inactive));
        assertThatThrownBy(() -> service.activateCarePlan(petId, inactive.getId(), ownerId))
                .isInstanceOf(BenjiCustomException.ResourceNotFoundException.class);

        CarePlan active = template(PetSpecies.DOG, AgeGroup.ADULT);
        active.setActive(true);
        when(carePlanRepository.findById(active.getId())).thenReturn(Optional.of(active));
        when(petCarePlanRepository.findByPetIdAndCarePlanIdAndStatus(
                petId, active.getId(), CarePlanStatus.ACTIVE))
                .thenReturn(Optional.of(new PetCarePlan()));
        assertThatThrownBy(() -> service.activateCarePlan(petId, active.getId(), ownerId))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
    }

    @Test
    void deactivateCancelsLinkedRemindersAndDeactivatesPlan() {
        UUID ownerId = UUID.randomUUID(), planId = UUID.randomUUID();
        PetCarePlan petPlan = new PetCarePlan();
        petPlan.setId(planId);
        petPlan.setOwnerId(ownerId);
        petPlan.setStatus(CarePlanStatus.ACTIVE);
        PetCarePlanItem item = new PetCarePlanItem();
        item.setReminderId(UUID.randomUUID());
        Reminder reminder = new Reminder();
        reminder.setId(item.getReminderId());
        reminder.setStatus(ReminderStatus.ACTIVE);
        when(petCarePlanRepository.findById(planId)).thenReturn(Optional.of(petPlan));
        when(petCarePlanItemRepository.findByPetCarePlanId(planId)).thenReturn(List.of(item));
        when(reminderRepository.findById(item.getReminderId())).thenReturn(Optional.of(reminder));

        service.deactivateCarePlan(planId, ownerId);

        assertThat(petPlan.getStatus()).isEqualTo(CarePlanStatus.DEACTIVATED);
        assertThat(petPlan.getDeactivatedAt()).isNotNull();
        assertThat(reminder.getStatus()).isEqualTo(ReminderStatus.CANCELLED);
        verify(petCarePlanRepository).save(petPlan);
        verify(reminderRepository).save(reminder);
    }

    @Test
    void listActiveTemplatesRequiresSpeciesWhenOnlyAgeGroupProvided() {
        assertThatThrownBy(() -> service.listActiveTemplates(null, AgeGroup.ADULT))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
    }

    private CarePlan template(PetSpecies species, AgeGroup ageGroup) {
        CarePlan plan = new CarePlan();
        plan.setId(UUID.randomUUID());
        plan.setName("Plan");
        plan.setSpecies(species);
        plan.setAgeGroup(ageGroup);
        plan.setActive(true);
        CarePlanItem item = new CarePlanItem();
        item.setId(UUID.randomUUID());
        item.setType(ReminderType.VACCINATION);
        item.setTitle("Vaccination");
        item.setIntervalValue(30);
        item.setIntervalUnit(IntervalUnit.DAYS);
        plan.addItem(item);
        return plan;
    }
}
