package social.benji.benji_backend_api.checkin.controller.dto;

import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record DailyCheckInResponse(
        UUID id,
        UUID petId,
        LocalDate checkInDate,
        AppetiteLevel appetite,
        EnergyLevel energy,
        WaterIntakeLevel waterIntake,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
