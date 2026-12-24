package social.benji.benji_backend_api.reminder.controller.dto;

import social.benji.benji_backend_api.reminder.domain.valueobject.NotificationType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationType type,
        String title,
        String body,
        String referenceType,
        UUID referenceId,
        boolean isRead,
        OffsetDateTime createdAt) {
}
