package social.benji.benji_backend_api.careplan.service;

import social.benji.benji_backend_api.careplan.controller.dto.CarePlanTemplateResponse;
import social.benji.benji_backend_api.careplan.controller.dto.CreateCarePlanRequest;
import social.benji.benji_backend_api.careplan.controller.dto.PetCarePlanResponse;
import social.benji.benji_backend_api.careplan.controller.dto.UpdateCarePlanRequest;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;

import java.util.List;
import java.util.UUID;

public interface CarePlanService {

    CarePlanTemplateResponse createTemplate(CreateCarePlanRequest request);

    CarePlanTemplateResponse updateTemplate(UUID templateId, UpdateCarePlanRequest request);

    CarePlanTemplateResponse getTemplate(UUID templateId);

    List<CarePlanTemplateResponse> listActiveTemplates(
            PetSpecies speciesFilter,
            AgeGroup ageGroupFilter
    );

    void deleteTemplate(UUID templateId);

    PetCarePlanResponse activateCarePlan(UUID petId, UUID carePlanId, UUID callerId);

    PetCarePlanResponse getPetCarePlan(UUID petCarePlanId, UUID callerId);

    List<PetCarePlanResponse> listPetCarePlans(UUID petId, UUID callerId);

    void deactivateCarePlan(UUID petCarePlanId, UUID callerId);
}
