package social.benji.benji_backend_api.checkin.controller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;

public record CreateDailyCheckInRequest(
        @NotNull AppetiteLevel appetite,
        @NotNull EnergyLevel energy,
        @NotNull WaterIntakeLevel waterIntake,
        @Size(max = 1000) String notes) {
}
