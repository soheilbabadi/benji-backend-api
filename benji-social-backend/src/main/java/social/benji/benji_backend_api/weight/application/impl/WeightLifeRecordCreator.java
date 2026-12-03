package social.benji.benji_backend_api.weight.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.weight.domain.entity.WeightMeasurement;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeightLifeRecordCreator {

    private final PetLifeRecordService petLifeRecordService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createEntry(WeightMeasurement measurement) {
        petLifeRecordService.create(
                measurement.getPetId(),
                measurement.getOwnerId(),
                new PetLifeRecordDtos.CreateRequest(
                        PetLifeRecordEventType.WEIGHT,
                        measurement.getMeasuredAt().toInstant(),
                        "Weight recorded: " + measurement.getWeightKg() + " kg",
                        buildDescription(measurement),
                        Map.of(
                                "source", "WEIGHT_MEASUREMENT",
                                "measurementId", measurement.getId().toString(),
                                "weightKg", measurement.getWeightKg().toPlainString()
                        )
                )
        );
    }

    private String buildDescription(WeightMeasurement measurement) {
        if (measurement.getNotes() != null && !measurement.getNotes().isBlank()) {
            return "Weight " + measurement.getWeightKg() + " kg. " + measurement.getNotes();
        }
        return "Weight " + measurement.getWeightKg() + " kg";
    }
}
