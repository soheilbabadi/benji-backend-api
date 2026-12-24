package social.benji.benji_backend_api.careplan.controller.dto;

import social.benji.benji_backend_api.careplan.domain.valueobject.CarePlanStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PetCarePlanResponse(
        UUID id,
        UUID petId,
        UUID carePlanId,
        String carePlanName,
        CarePlanStatus status,
        OffsetDateTime activatedAt,
        OffsetDateTime deactivatedAt,
        List<PetCarePlanItemResponse> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
