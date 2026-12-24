package social.benji.benji_backend_api.careplan.controller.dto;

import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record CarePlanTemplateResponse(
        UUID id,
        String name,
        String description,
        PetSpecies species,
        AgeGroup ageGroup,
        boolean isActive,
        List<CarePlanItemResponse> items,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
