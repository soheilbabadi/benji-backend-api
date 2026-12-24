package social.benji.benji_backend_api.careplan.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;

import java.util.List;

public record CreateCarePlanRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 2000) String description,
        @NotNull PetSpecies species,
        @NotNull AgeGroup ageGroup,
        @NotNull @Size(min = 1) List<CreateCarePlanItemRequest> items) {
}
