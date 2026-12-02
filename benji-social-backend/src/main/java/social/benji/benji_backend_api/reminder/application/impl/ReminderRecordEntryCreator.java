package social.benji.benji_backend_api.reminder.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.time.OffsetDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderRecordEntryCreator {

    private final PetLifeRecordService petLifeRecordService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createEntry(Reminder reminder, OffsetDateTime completedAt) {
        petLifeRecordService.create(
                reminder.getPetId(),
                reminder.getOwnerId(),
                new PetLifeRecordDtos.CreateRequest(
                        mapToEventType(reminder.getType()),
                        completedAt.toInstant(),
                        "Reminder completed: " + reminder.getTitle(),
                        buildRecordDescription(reminder, completedAt),
                        buildRecordMetadata(reminder)
                )
        );
    }

    private PetLifeRecordEventType mapToEventType(ReminderType type) {
        return switch (type) {
            case VACCINATION, DEWORMING -> PetLifeRecordEventType.VACCINATION_PREVENTIVE_CARE;
            case MEDICATION -> PetLifeRecordEventType.MEDICATION;
            case GROOMING -> PetLifeRecordEventType.GROOMING_HYGIENE;
            case VET_VISIT -> PetLifeRecordEventType.VETERINARY_VISIT;
            case WEIGHT_CHECK -> PetLifeRecordEventType.WEIGHT;
            case FOOD_CHANGE -> PetLifeRecordEventType.NUTRITION_DIET_CHANGE;
            case CUSTOM -> PetLifeRecordEventType.OTHER;
        };
    }

    private String buildRecordDescription(Reminder reminder, OffsetDateTime completedAt) {
        String description = reminder.getDescription();
        if (description == null || description.isBlank()) {
            return "Completed on " + completedAt.toLocalDate();
        }
        return "Completed on " + completedAt.toLocalDate() + ". " + description;
    }

    private Map<String, Object> buildRecordMetadata(Reminder reminder) {
        return Map.of(
                "source", "REMINDER",
                "reminderId", reminder.getId().toString(),
                "reminderType", reminder.getType().name());
    }
}
