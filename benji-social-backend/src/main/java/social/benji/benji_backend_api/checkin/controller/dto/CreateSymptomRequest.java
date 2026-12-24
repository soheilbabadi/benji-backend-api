package social.benji.benji_backend_api.checkin.controller.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateSymptomRequest(
        UUID checkInId,
        @NotNull SymptomType type,
        @NotNull SymptomSeverity severity,
        @Size(max = 500) String notes,
        @NotNull @PastOrPresent OffsetDateTime recordedAt) {
}
