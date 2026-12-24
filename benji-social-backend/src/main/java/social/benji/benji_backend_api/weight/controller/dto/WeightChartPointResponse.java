package social.benji.benji_backend_api.weight.controller.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record WeightChartPointResponse(
        String periodLabel,
        OffsetDateTime periodStart,
        BigDecimal averageWeightKg,
        BigDecimal minWeightKg,
        BigDecimal maxWeightKg,
        int count) {
}
