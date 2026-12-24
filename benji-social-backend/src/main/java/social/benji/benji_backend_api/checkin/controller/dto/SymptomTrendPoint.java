package social.benji.benji_backend_api.checkin.controller.dto;

import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;

import java.time.OffsetDateTime;

public record SymptomTrendPoint(
        String periodLabel,
        OffsetDateTime periodStart,
        SymptomType type,
        long count) {
}
