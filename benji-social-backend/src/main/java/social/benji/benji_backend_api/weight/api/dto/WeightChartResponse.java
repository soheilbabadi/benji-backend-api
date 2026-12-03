package social.benji.benji_backend_api.weight.api.dto;

import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record WeightChartResponse(
        ChartPeriod period,
        OffsetDateTime from,
        OffsetDateTime to,
        List<WeightChartPointResponse> points,
        BigDecimal overallMinWeightKg,
        BigDecimal overallMaxWeightKg,
        BigDecimal latestWeightKg,
        OffsetDateTime latestMeasuredAt) {
}
