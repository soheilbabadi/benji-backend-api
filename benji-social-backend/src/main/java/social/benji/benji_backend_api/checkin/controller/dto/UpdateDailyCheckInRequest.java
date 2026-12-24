package social.benji.benji_backend_api.checkin.controller.dto;

import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.checkin.domain.valueobject.AppetiteLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.EnergyLevel;
import social.benji.benji_backend_api.checkin.domain.valueobject.WaterIntakeLevel;

public record UpdateDailyCheckInRequest(
        AppetiteLevel appetite,
        EnergyLevel energy,
        WaterIntakeLevel waterIntake,
        @Size(max = 1000) String notes) {
}
