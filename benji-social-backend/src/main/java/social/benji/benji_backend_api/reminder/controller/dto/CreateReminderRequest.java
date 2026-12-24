package social.benji.benji_backend_api.reminder.controller.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.time.OffsetDateTime;

public record CreateReminderRequest(
        @NotNull ReminderType type,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @Min(1) Integer intervalValue,
        IntervalUnit intervalUnit,
        @NotNull Boolean isRecurring,
        @NotNull @FutureOrPresent OffsetDateTime nextDueAt) {
}
