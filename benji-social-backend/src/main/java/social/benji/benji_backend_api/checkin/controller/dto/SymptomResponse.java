package social.benji.benji_backend_api.checkin.controller.dto;

import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SymptomResponse(
        UUID id,
        UUID petId,
        UUID checkInId,
        SymptomType type,
        SymptomSeverity severity,
        String notes,
        OffsetDateTime recordedAt,
        OffsetDateTime createdAt) {
}
