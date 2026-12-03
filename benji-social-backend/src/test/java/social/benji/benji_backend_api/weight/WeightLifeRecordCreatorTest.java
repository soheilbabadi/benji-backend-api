package social.benji.benji_backend_api.weight;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.weight.application.impl.WeightLifeRecordCreator;
import social.benji.benji_backend_api.weight.domain.entity.WeightMeasurement;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WeightLifeRecordCreatorTest {
    @Test
    void createsWeightLifeRecordWithMetadataAndNotes() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        WeightLifeRecordCreator creator = new WeightLifeRecordCreator(lifeRecordService);
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID(), measurementId = UUID.randomUUID();
        WeightMeasurement measurement = new WeightMeasurement();
        measurement.setId(measurementId);
        measurement.setPetId(petId);
        measurement.setOwnerId(ownerId);
        measurement.setWeightKg(new BigDecimal("12.50"));
        measurement.setMeasuredAt(OffsetDateTime.now(ZoneOffset.UTC).minusHours(1));
        measurement.setNotes("After walk");

        creator.createEntry(measurement);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(eq(petId), eq(ownerId), captor.capture());
        PetLifeRecordDtos.CreateRequest request = captor.getValue();
        assertThat(request.eventType()).isEqualTo(PetLifeRecordEventType.WEIGHT);
        assertThat(request.occurredAt()).isEqualTo(measurement.getMeasuredAt().toInstant());
        assertThat(request.title()).isEqualTo("Weight recorded: 12.50 kg");
        assertThat(request.notes()).isEqualTo("Weight 12.50 kg. After walk");
        assertThat(request.metadata()).containsEntry("source", "WEIGHT_MEASUREMENT")
                .containsEntry("measurementId", measurementId.toString())
                .containsEntry("weightKg", "12.50");
    }

    @Test
    void omitsNotesFromDescriptionWhenBlank() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        WeightLifeRecordCreator creator = new WeightLifeRecordCreator(lifeRecordService);
        WeightMeasurement measurement = new WeightMeasurement();
        measurement.setId(UUID.randomUUID());
        measurement.setPetId(UUID.randomUUID());
        measurement.setOwnerId(UUID.randomUUID());
        measurement.setWeightKg(new BigDecimal("8.00"));
        measurement.setMeasuredAt(OffsetDateTime.now(ZoneOffset.UTC));
        measurement.setNotes(" ");

        creator.createEntry(measurement);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(any(), any(), captor.capture());
        assertThat(captor.getValue().notes()).isEqualTo("Weight 8.00 kg");
    }
}
