package social.benji.benji_backend_api.checkin.controller.dto;

import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record SymptomTrendResponse(
        OffsetDateTime from,
        OffsetDateTime to,
        List<SymptomTrendPoint> points,
        Map<SymptomType, Long> totalCountByType,
        List<SymptomType> mostFrequentTypes) {
}
