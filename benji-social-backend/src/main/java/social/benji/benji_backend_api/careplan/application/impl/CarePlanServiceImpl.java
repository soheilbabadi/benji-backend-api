package social.benji.benji_backend_api.careplan.application.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.careplan.api.dto.CarePlanItemResponse;
import social.benji.benji_backend_api.careplan.api.dto.CarePlanTemplateResponse;
import social.benji.benji_backend_api.careplan.api.dto.CreateCarePlanItemRequest;
import social.benji.benji_backend_api.careplan.api.dto.CreateCarePlanRequest;
import social.benji.benji_backend_api.careplan.api.dto.PetCarePlanItemResponse;
import social.benji.benji_backend_api.careplan.api.dto.PetCarePlanResponse;
import social.benji.benji_backend_api.careplan.api.dto.UpdateCarePlanRequest;
import social.benji.benji_backend_api.careplan.application.CarePlanService;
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
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarePlanServiceImpl implements CarePlanService {

    private final CarePlanRepository carePlanRepository;
    private final PetCarePlanRepository petCarePlanRepository;
    private final PetCarePlanItemRepository petCarePlanItemRepository;
    private final PetService petService;
    private final ReminderRepository reminderRepository;

    @Override
    @Transactional
    public CarePlanTemplateResponse createTemplate(CreateCarePlanRequest request) {
        CarePlan carePlan = new CarePlan();
        carePlan.setId(UUID.randomUUID());
        carePlan.setName(request.name());
        carePlan.setDescription(request.description());
        carePlan.setSpecies(request.species());
        carePlan.setAgeGroup(request.ageGroup());
        carePlan.setActive(true);
        addItems(carePlan, request.items());
        return toResponse(carePlanRepository.save(carePlan));
    }

    @Override
    @Transactional
    public CarePlanTemplateResponse updateTemplate(
            UUID templateId,
            UpdateCarePlanRequest request) {
        CarePlan carePlan = requireTemplate(templateId);
        if (request.name() != null) {
            carePlan.setName(request.name());
        }
        if (request.description() != null) {
            carePlan.setDescription(request.description());
        }
        if (request.species() != null) {
            carePlan.setSpecies(request.species());
        }
        if (request.ageGroup() != null) {
            carePlan.setAgeGroup(request.ageGroup());
        }
        if (request.isActive() != null) {
            carePlan.setActive(request.isActive());
        }
        if (request.items() != null && !request.items().isEmpty()) {
            carePlan.getItems().clear();
            addItems(carePlan, request.items());
        }
        return toResponse(carePlanRepository.save(carePlan));
    }

    @Override
    @Transactional(readOnly = true)
    public CarePlanTemplateResponse getTemplate(UUID templateId) {
        return toResponse(requireTemplate(templateId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarePlanTemplateResponse> listActiveTemplates(
            PetSpecies speciesFilter,
            AgeGroup ageGroupFilter) {
        List<CarePlan> templates;
        if (speciesFilter == null && ageGroupFilter == null) {
            templates = carePlanRepository.findByIsActiveTrueOrderByNameAsc();
        } else if (speciesFilter != null && ageGroupFilter == null) {
            templates = carePlanRepository.findByIsActiveTrueAndSpeciesInOrderByNameAsc(
                    expandSpecies(speciesFilter));
        } else if (speciesFilter != null) {
            templates = carePlanRepository
                    .findByIsActiveTrueAndSpeciesInAndAgeGroupInOrderByNameAsc(
                            expandSpecies(speciesFilter),
                            expandAgeGroup(ageGroupFilter));
        } else {
            throw new BenjiCustomException.ValidationException(
                    "Species filter is required when ageGroup is provided");
        }
        return templates.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteTemplate(UUID templateId) {
        CarePlan carePlan = requireTemplate(templateId);
        carePlan.setActive(false);
        carePlanRepository.save(carePlan);
    }

    @Override
    @Transactional
    public PetCarePlanResponse activateCarePlan(
            UUID petId,
            UUID carePlanId,
            UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        CarePlan carePlan = carePlanRepository.findById(carePlanId)
                .filter(CarePlan::isActive)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Care plan template not found or inactive"));

        petCarePlanRepository.findByPetIdAndCarePlanIdAndStatus(
                        petId,
                        carePlanId,
                        CarePlanStatus.ACTIVE)
                .ifPresent(active -> {
                    throw new BenjiCustomException.ValidationException(
                            "Care plan already active for this pet");
                });

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        PetCarePlan petCarePlan = new PetCarePlan();
        petCarePlan.setId(UUID.randomUUID());
        petCarePlan.setPetId(petId);
        petCarePlan.setOwnerId(callerId);
        petCarePlan.setCarePlanId(carePlanId);
        petCarePlan.setStatus(CarePlanStatus.ACTIVE);
        petCarePlan.setActivatedAt(now);
        petCarePlan.setDeactivatedAt(null);
        PetCarePlan savedPetCarePlan = petCarePlanRepository.save(petCarePlan);

        for (CarePlanItem carePlanItem : carePlan.getItems()) {
            Reminder reminder = new Reminder();
            reminder.setId(UUID.randomUUID());
            reminder.setPetId(petId);
            reminder.setOwnerId(callerId);
            reminder.setType(carePlanItem.getType());
            reminder.setTitle(carePlanItem.getTitle());
            reminder.setDescription(carePlanItem.getDescription());
            reminder.setIntervalValue(carePlanItem.getIntervalValue());
            reminder.setIntervalUnit(carePlanItem.getIntervalUnit());
            reminder.setRecurring(true);
            reminder.setNextDueAt(now);
            reminder.setLastCompletedAt(null);
            reminder.setStatus(ReminderStatus.ACTIVE);
            reminder.setSourceType(ReminderSourceType.CARE_PLAN);
            reminder.setSourceId(null);
            Reminder savedReminder = reminderRepository.save(reminder);

            PetCarePlanItem petCarePlanItem = new PetCarePlanItem();
            petCarePlanItem.setId(UUID.randomUUID());
            petCarePlanItem.setPetCarePlanId(savedPetCarePlan.getId());
            petCarePlanItem.setCarePlanItemId(carePlanItem.getId());
            petCarePlanItem.setReminderId(savedReminder.getId());
            PetCarePlanItem savedPetCarePlanItem =
                    petCarePlanItemRepository.save(petCarePlanItem);

            savedReminder.setSourceId(savedPetCarePlanItem.getId());
            reminderRepository.save(savedReminder);
        }

        return toPetCarePlanResponse(savedPetCarePlan, carePlan);
    }

    @Override
    @Transactional(readOnly = true)
    public PetCarePlanResponse getPetCarePlan(UUID petCarePlanId, UUID callerId) {
        PetCarePlan petCarePlan = petCarePlanRepository.findById(petCarePlanId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Pet care plan not found"));
        requirePetCarePlanAccess(petCarePlan, callerId);
        return toPetCarePlanResponse(petCarePlan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PetCarePlanResponse> listPetCarePlans(UUID petId, UUID callerId) {
        petService.requireOwnedPet(petId, callerId);
        return petCarePlanRepository.findByPetIdOrderByActivatedAtDesc(petId).stream()
                .map(this::toPetCarePlanResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deactivateCarePlan(UUID petCarePlanId, UUID callerId) {
        PetCarePlan petCarePlan = petCarePlanRepository.findById(petCarePlanId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Pet care plan not found"));
        requirePetCarePlanOwner(petCarePlan, callerId);
        if (petCarePlan.getStatus() == CarePlanStatus.DEACTIVATED) {
            throw new BenjiCustomException.ValidationException(
                    "Care plan is already deactivated");
        }

        petCarePlan.setStatus(CarePlanStatus.DEACTIVATED);
        petCarePlan.setDeactivatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        for (PetCarePlanItem item : petCarePlanItemRepository
                .findByPetCarePlanId(petCarePlanId)) {
            Reminder reminder = reminderRepository.findById(item.getReminderId())
                    .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                            "Care plan reminder not found"));
            reminder.setStatus(ReminderStatus.CANCELLED);
            reminderRepository.save(reminder);
        }
        petCarePlanRepository.save(petCarePlan);
    }

    private CarePlan requireTemplate(UUID templateId) {
        return carePlanRepository.findById(templateId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Care plan template not found"));
    }

    private List<PetSpecies> expandSpecies(PetSpecies species) {
        return switch (species) {
            case DOG -> List.of(PetSpecies.DOG, PetSpecies.BOTH);
            case CAT -> List.of(PetSpecies.CAT, PetSpecies.BOTH);
            case BOTH -> List.of(PetSpecies.BOTH);
        };
    }

    private List<AgeGroup> expandAgeGroup(AgeGroup ageGroup) {
        return switch (ageGroup) {
            case PUPPY -> List.of(AgeGroup.PUPPY, AgeGroup.ALL);
            case ADULT -> List.of(AgeGroup.ADULT, AgeGroup.ALL);
            case SENIOR -> List.of(AgeGroup.SENIOR, AgeGroup.ALL);
            case ALL -> List.of(AgeGroup.ALL);
        };
    }

    private void addItems(CarePlan carePlan, List<CreateCarePlanItemRequest> requests) {
        for (int index = 0; index < requests.size(); index++) {
            CreateCarePlanItemRequest request = requests.get(index);
            CarePlanItem item = new CarePlanItem();
            item.setId(UUID.randomUUID());
            item.setType(request.type());
            item.setTitle(request.title());
            item.setDescription(request.description());
            item.setIntervalValue(request.intervalValue());
            item.setIntervalUnit(request.intervalUnit());
            item.setSortOrder(index);
            item.setCarePlan(carePlan);
            carePlan.getItems().add(item);
        }
    }

    private void requirePetCarePlanOwner(PetCarePlan petCarePlan, UUID callerId) {
        if (!petCarePlan.getOwnerId().equals(callerId)) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
    }

    private void requirePetCarePlanAccess(PetCarePlan petCarePlan, UUID callerId) {
        if (petCarePlan.getOwnerId().equals(callerId)) {
            return;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (!isAdmin) {
            throw new BenjiCustomException.ResourceForbiddenException("Access denied");
        }
    }

    private PetCarePlanResponse toPetCarePlanResponse(PetCarePlan petCarePlan) {
        CarePlan carePlan = carePlanRepository.findById(petCarePlan.getCarePlanId())
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Care plan template not found"));
        return toPetCarePlanResponse(petCarePlan, carePlan);
    }

    private PetCarePlanResponse toPetCarePlanResponse(
            PetCarePlan petCarePlan,
            CarePlan carePlan) {
        Map<UUID, CarePlanItem> templateItems = carePlan.getItems().stream()
                .collect(Collectors.toMap(CarePlanItem::getId, item -> item));
        List<PetCarePlanItemResponse> items = petCarePlanItemRepository
                .findByPetCarePlanId(petCarePlan.getId())
                .stream()
                .map(item -> {
                    CarePlanItem templateItem = templateItems.get(item.getCarePlanItemId());
                    if (templateItem == null) {
                        throw new BenjiCustomException.ResourceNotFoundException(
                                "Care plan item not found");
                    }
                    return new PetCarePlanItemResponse(
                            item.getId(),
                            item.getCarePlanItemId(),
                            item.getReminderId(),
                            templateItem.getTitle(),
                            templateItem.getType(),
                            templateItem.getIntervalValue(),
                            templateItem.getIntervalUnit());
                })
                .toList();
        return new PetCarePlanResponse(
                petCarePlan.getId(),
                petCarePlan.getPetId(),
                petCarePlan.getCarePlanId(),
                carePlan.getName(),
                petCarePlan.getStatus(),
                petCarePlan.getActivatedAt(),
                petCarePlan.getDeactivatedAt(),
                items,
                petCarePlan.getCreatedAt(),
                petCarePlan.getUpdatedAt());
    }

    private CarePlanTemplateResponse toResponse(CarePlan carePlan) {
        List<CarePlanItemResponse> items = carePlan.getItems().stream()
                .map(item -> new CarePlanItemResponse(
                        item.getId(),
                        item.getType(),
                        item.getTitle(),
                        item.getDescription(),
                        item.getIntervalValue(),
                        item.getIntervalUnit(),
                        item.getSortOrder()))
                .sorted((left, right) -> Integer.compare(left.sortOrder(), right.sortOrder()))
                .toList();
        return new CarePlanTemplateResponse(
                carePlan.getId(),
                carePlan.getName(),
                carePlan.getDescription(),
                carePlan.getSpecies(),
                carePlan.getAgeGroup(),
                carePlan.isActive(),
                items,
                carePlan.getCreatedAt(),
                carePlan.getUpdatedAt());
    }
}
