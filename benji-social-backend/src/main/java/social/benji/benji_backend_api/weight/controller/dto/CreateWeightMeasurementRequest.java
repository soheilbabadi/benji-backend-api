package social.benji.benji_backend_api.weight.controller.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CreateWeightMeasurementRequest(
        @NotNull
        @DecimalMin("0.01")
        @DecimalMax("200.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal weightKg,
        @NotNull @PastOrPresent OffsetDateTime measuredAt,
        @Size(max = 500) String notes) {
}
