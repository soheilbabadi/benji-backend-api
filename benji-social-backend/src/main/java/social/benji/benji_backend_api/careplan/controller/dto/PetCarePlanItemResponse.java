package social.benji.benji_backend_api.careplan.controller.dto;

import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.util.UUID;

public record PetCarePlanItemResponse(
        UUID id,
        UUID carePlanItemId,
        UUID reminderId,
        String title,
        ReminderType type,
        Integer intervalValue,
        IntervalUnit intervalUnit) {
}
