package social.benji.benji_backend_api.checkin.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SymptomLifeRecordCreator {

    private final PetLifeRecordService petLifeRecordService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createEntry(Symptom symptom) {
        petLifeRecordService.create(
                symptom.getPetId(),
                symptom.getOwnerId(),
                new PetLifeRecordDtos.CreateRequest(
                        PetLifeRecordEventType.OTHER,
                        symptom.getRecordedAt().toInstant(),
                        buildTitle(symptom),
                        buildDescription(symptom),
                        buildMetadata(symptom)
                )
        );
    }

    private String buildTitle(Symptom symptom) {
        return "Severe symptom: " + symptom.getType().name();
    }

    private String buildDescription(Symptom symptom) {
        if (symptom.getNotes() != null && !symptom.getNotes().isBlank()) {
            return "Severe " + symptom.getType()
                    + " (severity: SEVERE). " + symptom.getNotes();
        }
        return "Severe " + symptom.getType() + " (severity: SEVERE)";
    }

    private Map<String, Object> buildMetadata(Symptom symptom) {
        return Map.of(
                "source", "SYMPTOM",
                "symptomId", symptom.getId().toString(),
                "symptomType", symptom.getType().name()
        );
    }
}
