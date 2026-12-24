package social.benji.benji_backend_api.careplan.controller.dto;

import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;

import java.util.List;

public record UpdateCarePlanRequest(
        @Size(max = 200) String name,
        @Size(max = 2000) String description,
        PetSpecies species,
        AgeGroup ageGroup,
        Boolean isActive,
        List<CreateCarePlanItemRequest> items) {
}
