package social.benji.benji_backend_api.reminder.controller.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;

import java.time.OffsetDateTime;

public record UpdateReminderRequest(
        @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @Min(1) Integer intervalValue,
        IntervalUnit intervalUnit,
        Boolean isRecurring,
        @FutureOrPresent OffsetDateTime nextDueAt) {
}
