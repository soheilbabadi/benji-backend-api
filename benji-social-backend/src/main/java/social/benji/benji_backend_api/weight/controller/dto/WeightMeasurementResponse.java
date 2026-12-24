package social.benji.benji_backend_api.weight.controller.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record WeightMeasurementResponse(
        UUID id,
        UUID petId,
        BigDecimal weightKg,
        OffsetDateTime measuredAt,
        String notes,
        OffsetDateTime createdAt) {
}
