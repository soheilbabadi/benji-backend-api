package social.benji.benji_backend_api.weight.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import social.benji.benji_backend_api.weight.controller.dto.CreateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.controller.dto.UpdateWeightMeasurementRequest;
import social.benji.benji_backend_api.weight.controller.dto.WeightMeasurementResponse;
import social.benji.benji_backend_api.weight.controller.dto.WeightChartResponse;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface WeightMeasurementService {

    WeightMeasurementResponse create(
            UUID petId,
            CreateWeightMeasurementRequest request,
            UUID callerId
    );

    WeightMeasurementResponse getById(
            UUID petId,
            UUID measurementId,
            UUID callerId
    );

    Page<WeightMeasurementResponse> list(
            UUID petId,
            UUID callerId,
            Pageable pageable
    );

    List<WeightMeasurementResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            OffsetDateTime from,
            OffsetDateTime to
    );

    WeightMeasurementResponse update(
            UUID petId,
            UUID measurementId,
            UpdateWeightMeasurementRequest request,
            UUID callerId
    );

    void delete(UUID petId, UUID measurementId, UUID callerId);

    WeightChartResponse getChart(
            UUID petId,
            UUID callerId,
            ChartPeriod period,
            OffsetDateTime from,
            OffsetDateTime to
    );
}
