package social.benji.benji_backend_api.careplan.controller.dto;

import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.util.UUID;

public record CarePlanItemResponse(
        UUID id,
        ReminderType type,
        String title,
        String description,
        Integer intervalValue,
        IntervalUnit intervalUnit,
        int sortOrder) {
}
