package social.benji.benji_backend_api.checkin.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import social.benji.benji_backend_api.checkin.controller.dto.CreateDailyCheckInRequest;
import social.benji.benji_backend_api.checkin.controller.dto.DailyCheckInResponse;
import social.benji.benji_backend_api.checkin.controller.dto.UpdateDailyCheckInRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DailyCheckInService {

    DailyCheckInResponse createToday(
            UUID petId,
            CreateDailyCheckInRequest request,
            UUID callerId
    );

    DailyCheckInResponse getToday(UUID petId, UUID callerId);

    DailyCheckInResponse getById(UUID petId, UUID checkInId, UUID callerId);

    Page<DailyCheckInResponse> list(UUID petId, UUID callerId, Pageable pageable);

    List<DailyCheckInResponse> listByDateRange(
            UUID petId,
            UUID callerId,
            LocalDate from,
            LocalDate to
    );

    DailyCheckInResponse update(
            UUID petId,
            UUID checkInId,
            UpdateDailyCheckInRequest request,
            UUID callerId
    );

    void delete(UUID petId, UUID checkInId, UUID callerId);
}
