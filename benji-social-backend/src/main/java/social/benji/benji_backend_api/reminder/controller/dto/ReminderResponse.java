package social.benji.benji_backend_api.reminder.controller.dto;

import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ReminderResponse(
        UUID id,
        UUID petId,
        UUID ownerId,
        ReminderType type,
        String title,
        String description,
        Integer intervalValue,
        IntervalUnit intervalUnit,
        boolean isRecurring,
        OffsetDateTime nextDueAt,
        OffsetDateTime lastCompletedAt,
        ReminderStatus status,
        ReminderSourceType sourceType,
        UUID sourceId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
