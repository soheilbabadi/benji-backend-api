package social.benji.benji_backend_api.checkin;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import social.benji.benji_backend_api.checkin.application.impl.SymptomLifeRecordCreator;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SymptomLifeRecordCreatorTest {
    @Test
    void createsSevereSymptomLifeRecordWithDescriptionAndMetadata() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        SymptomLifeRecordCreator creator = new SymptomLifeRecordCreator(lifeRecordService);
        UUID petId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID symptomId = UUID.randomUUID();
        OffsetDateTime recordedAt = OffsetDateTime.now(ZoneOffset.UTC).minusHours(1);
        Symptom symptom = symptom(petId, ownerId, symptomId, recordedAt);
        symptom.setNotes("After food");

        creator.createEntry(symptom);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(eq(petId), eq(ownerId), captor.capture());
        PetLifeRecordDtos.CreateRequest request = captor.getValue();
        assertThat(request.eventType()).isEqualTo(PetLifeRecordEventType.OTHER);
        assertThat(request.occurredAt()).isEqualTo(recordedAt.toInstant());
        assertThat(request.title()).isEqualTo("Severe symptom: VOMITING");
        assertThat(request.notes()).isEqualTo(
                "Severe VOMITING (severity: SEVERE). After food");
        assertThat(request.metadata())
                .containsOnlyKeys("source", "symptomId", "symptomType")
                .containsEntry("source", "SYMPTOM")
                .containsEntry("symptomId", symptomId.toString())
                .containsEntry("symptomType", "VOMITING");
    }

    @Test
    void omitsNotesFromDescriptionWhenBlank() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        SymptomLifeRecordCreator creator = new SymptomLifeRecordCreator(lifeRecordService);
        Symptom symptom = symptom(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                OffsetDateTime.now(ZoneOffset.UTC));
        symptom.setNotes(" ");

        creator.createEntry(symptom);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(any(), any(), captor.capture());
        assertThat(captor.getValue().notes())
                .isEqualTo("Severe VOMITING (severity: SEVERE)");
    }

    private Symptom symptom(UUID petId, UUID ownerId, UUID id, OffsetDateTime recordedAt) {
        Symptom symptom = new Symptom();
        symptom.setId(id);
        symptom.setPetId(petId);
        symptom.setOwnerId(ownerId);
        symptom.setType(SymptomType.VOMITING);
        symptom.setSeverity(SymptomSeverity.SEVERE);
        symptom.setRecordedAt(recordedAt);
        return symptom;
    }
}
