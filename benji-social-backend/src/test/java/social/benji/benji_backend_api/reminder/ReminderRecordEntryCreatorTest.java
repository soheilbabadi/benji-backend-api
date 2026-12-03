package social.benji.benji_backend_api.reminder;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos;
import social.benji.benji_backend_api.pet.service.PetLifeRecordService;
import social.benji.benji_backend_api.pet.valueobject.PetLifeRecordEventType;
import social.benji.benji_backend_api.reminder.application.impl.ReminderRecordEntryCreator;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ReminderRecordEntryCreatorTest {
    @Test
    void mapsTypesAndIncludesDescriptionAndMetadata() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        ReminderRecordEntryCreator creator = new ReminderRecordEntryCreator(lifeRecordService);
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID(), reminderId = UUID.randomUUID();
        Reminder reminder = new Reminder();
        reminder.setId(reminderId);
        reminder.setPetId(petId);
        reminder.setOwnerId(ownerId);
        reminder.setType(ReminderType.VACCINATION);
        reminder.setTitle("Rabies booster");
        reminder.setDescription("Clinic visit");
        OffsetDateTime completedAt = OffsetDateTime.now(ZoneOffset.UTC);

        creator.createEntry(reminder, completedAt);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(eq(petId), eq(ownerId), captor.capture());
        PetLifeRecordDtos.CreateRequest request = captor.getValue();
        assertThat(request.eventType()).isEqualTo(PetLifeRecordEventType.VACCINATION_PREVENTIVE_CARE);
        assertThat(request.title()).isEqualTo("Reminder completed: Rabies booster");
        assertThat(request.notes()).contains("Clinic visit").contains(completedAt.toLocalDate().toString());
        assertThat(request.metadata()).containsEntry("source", "REMINDER")
                .containsEntry("reminderId", reminderId.toString())
                .containsEntry("reminderType", "VACCINATION");
    }

    @Test
    void fallbackDescriptionUsesCompletedDateWhenDescriptionBlank() {
        PetLifeRecordService lifeRecordService = mock(PetLifeRecordService.class);
        ReminderRecordEntryCreator creator = new ReminderRecordEntryCreator(lifeRecordService);
        Reminder reminder = new Reminder();
        reminder.setId(UUID.randomUUID());
        reminder.setPetId(UUID.randomUUID());
        reminder.setOwnerId(UUID.randomUUID());
        reminder.setType(ReminderType.CUSTOM);
        reminder.setTitle("Custom");
        reminder.setDescription(" ");
        OffsetDateTime completedAt = OffsetDateTime.now(ZoneOffset.UTC);

        creator.createEntry(reminder, completedAt);

        ArgumentCaptor<PetLifeRecordDtos.CreateRequest> captor =
                ArgumentCaptor.forClass(PetLifeRecordDtos.CreateRequest.class);
        verify(lifeRecordService).create(any(), any(), captor.capture());
        assertThat(captor.getValue().notes()).isEqualTo("Completed on " + completedAt.toLocalDate());
        assertThat(captor.getValue().eventType()).isEqualTo(PetLifeRecordEventType.OTHER);
    }
}
