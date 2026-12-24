package social.benji.benji_backend_api.checkin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import social.benji.benji_backend_api.checkin.controller.dto.CreateSymptomRequest;
import social.benji.benji_backend_api.checkin.controller.dto.SymptomResponse;
import social.benji.benji_backend_api.checkin.controller.dto.SymptomTrendResponse;
import social.benji.benji_backend_api.checkin.controller.dto.UpdateSymptomRequest;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface SymptomService {

    SymptomResponse create(UUID petId, CreateSymptomRequest request, UUID callerId);

    SymptomResponse getById(UUID petId, UUID symptomId, UUID callerId);

    Page<SymptomResponse> list(
            UUID petId,
            UUID callerId,
            SymptomType typeFilter,
            Pageable pageable
    );

    List<SymptomResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            OffsetDateTime from,
            OffsetDateTime to
    );

    List<SymptomResponse> listByCheckIn(
            UUID petId,
            UUID checkInId,
            UUID callerId
    );

    SymptomResponse update(
            UUID petId,
            UUID symptomId,
            UpdateSymptomRequest request,
            UUID callerId
    );

    void delete(UUID petId, UUID symptomId, UUID callerId);

    SymptomTrendResponse getTrend(
            UUID petId,
            UUID callerId,
            OffsetDateTime from,
            OffsetDateTime to,
            ChartPeriod period
    );
}
