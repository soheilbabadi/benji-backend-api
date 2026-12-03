package social.benji.benji_backend_api.reminder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.reminder.api.dto.CreateReminderRequest;
import social.benji.benji_backend_api.reminder.api.dto.ReminderResponse;
import social.benji.benji_backend_api.reminder.api.dto.UpdateReminderRequest;
import social.benji.benji_backend_api.reminder.application.impl.ReminderRecordEntryCreator;
import social.benji.benji_backend_api.reminder.application.impl.ReminderServiceImpl;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderDueRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReminderServiceTest {
    private ReminderRepository reminderRepository;
    private ReminderDueRepository dueRepository;
    private PetService petService;
    private ReminderRecordEntryCreator recordCreator;
    private ReminderServiceImpl service;

    @BeforeEach
    void setUp() {
        reminderRepository = mock(ReminderRepository.class);
        dueRepository = mock(ReminderDueRepository.class);
        petService = mock(PetService.class);
        recordCreator = mock(ReminderRecordEntryCreator.class);
        service = new ReminderServiceImpl(reminderRepository, dueRepository, petService, recordCreator);
    }

    @Test
    void create_savesOwnedRecurringReminder() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        OffsetDateTime due = OffsetDateTime.now(ZoneOffset.UTC).plusDays(1);
        CreateReminderRequest request = new CreateReminderRequest(
                ReminderType.MEDICATION, "Medication", "At breakfast", 7, IntervalUnit.DAYS, true, due);
        when(reminderRepository.save(any(Reminder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReminderResponse response = service.create(petId, request, ownerId);

        assertThat(response.petId()).isEqualTo(petId);
        assertThat(response.ownerId()).isEqualTo(ownerId);
        assertThat(response.status()).isEqualTo(ReminderStatus.ACTIVE);
        assertThat(response.isRecurring()).isTrue();
        verify(petService).requireOwnedPet(petId, ownerId);
        verify(reminderRepository).save(any(Reminder.class));
    }

    @Test
    void create_rejectsNullRequestBeforeOwnershipCheck() {
        assertThatThrownBy(() -> service.create(UUID.randomUUID(), null, UUID.randomUUID()))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        verifyNoInteractions(petService);
    }

    @Test
    void create_rejectsInvalidRecurrence() {
        UUID petId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        CreateReminderRequest request = new CreateReminderRequest(
                ReminderType.CUSTOM, "Task", null, null, null, true,
                OffsetDateTime.now(ZoneOffset.UTC).plusDays(1));
        assertThatThrownBy(() -> service.create(petId, request, ownerId))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        verify(reminderRepository, never()).save(any());
    }

    @Test
    void complete_recurringReminderReschedulesAndCreatesLifeRecord() {
        UUID reminderId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        reminder.setId(reminderId);
        reminder.setRecurring(true);
        reminder.setIntervalValue(2);
        reminder.setIntervalUnit(IntervalUnit.WEEKS);
        when(reminderRepository.findByIdAndOwnerId(reminderId, ownerId)).thenReturn(Optional.of(reminder));
        when(dueRepository.findByReminderIdAndStatus(reminderId, DueStatus.PENDING)).thenReturn(List.of());
        when(reminderRepository.save(any(Reminder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReminderResponse response = service.complete(reminderId, ownerId);

        assertThat(response.status()).isEqualTo(ReminderStatus.ACTIVE);
        assertThat(reminder.getLastCompletedAt()).isNotNull();
        assertThat(reminder.getNextDueAt()).isAfter(reminder.getLastCompletedAt());
        verify(recordCreator).createEntry(eq(reminder), any(OffsetDateTime.class));
    }

    @Test
    void completeNonRecurringMarksCompleted() {
        UUID ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        reminder.setRecurring(false);
        when(reminderRepository.findByIdAndOwnerId(reminder.getId(), ownerId)).thenReturn(Optional.of(reminder));
        when(dueRepository.findByReminderIdAndStatus(reminder.getId(), DueStatus.PENDING)).thenReturn(List.of());
        when(reminderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ReminderResponse response = service.complete(reminder.getId(), ownerId);

        assertThat(response.status()).isEqualTo(ReminderStatus.COMPLETED);
    }

    @Test
    void updateNextDueSkipsPendingDueRows() {
        UUID ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        ReminderDue due = new ReminderDue();
        due.setStatus(DueStatus.PENDING);
        when(reminderRepository.findByIdAndOwnerId(reminder.getId(), ownerId)).thenReturn(Optional.of(reminder));
        when(dueRepository.findByReminderIdAndStatus(reminder.getId(), DueStatus.PENDING)).thenReturn(List.of(due));
        when(reminderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        OffsetDateTime changed = OffsetDateTime.now(ZoneOffset.UTC).plusDays(5);

        service.update(reminder.getId(),
                new UpdateReminderRequest(null, null, null, null, null, changed), ownerId);

        assertThat(due.getStatus()).isEqualTo(DueStatus.SKIPPED);
        verify(dueRepository).saveAll(List.of(due));
    }

    @Test
    void pauseAndResumeEnforceStatusTransitions() {
        UUID ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        reminder.setStatus(ReminderStatus.ACTIVE);
        when(reminderRepository.findByIdAndOwnerId(reminder.getId(), ownerId)).thenReturn(Optional.of(reminder));
        when(reminderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.pause(reminder.getId(), ownerId);
        assertThat(reminder.getStatus()).isEqualTo(ReminderStatus.PAUSED);
        service.resume(reminder.getId(), ownerId);
        assertThat(reminder.getStatus()).isEqualTo(ReminderStatus.ACTIVE);
    }

    @Test
    void cancelSkipsPendingRowsAndSetsCancelled() {
        UUID ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        ReminderDue due = new ReminderDue();
        due.setStatus(DueStatus.PENDING);
        when(reminderRepository.findByIdAndOwnerId(reminder.getId(), ownerId)).thenReturn(Optional.of(reminder));
        when(dueRepository.findByReminderIdAndStatus(reminder.getId(), DueStatus.PENDING)).thenReturn(List.of(due));

        service.cancel(reminder.getId(), ownerId);

        assertThat(reminder.getStatus()).isEqualTo(ReminderStatus.CANCELLED);
        assertThat(due.getStatus()).isEqualTo(DueStatus.SKIPPED);
        verify(reminderRepository).save(reminder);
    }

    @Test
    void listByOwnerHonorsOptionalStatusFilter() {
        UUID ownerId = UUID.randomUUID();
        Reminder reminder = reminder(ownerId);
        when(reminderRepository.findByOwnerIdAndStatusOrderByNextDueAtAsc(ownerId, ReminderStatus.ACTIVE))
                .thenReturn(List.of(reminder));

        List<ReminderResponse> responses = service.listByOwner(ownerId, ReminderStatus.ACTIVE);

        assertThat(responses).hasSize(1);
    }

    private Reminder reminder(UUID ownerId) {
        Reminder reminder = new Reminder();
        reminder.setId(UUID.randomUUID());
        reminder.setPetId(UUID.randomUUID());
        reminder.setOwnerId(ownerId);
        reminder.setType(ReminderType.VACCINATION);
        reminder.setTitle("Vaccination");
        reminder.setNextDueAt(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1));
        reminder.setStatus(ReminderStatus.ACTIVE);
        reminder.setSourceType(social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType.MANUAL);
        return reminder;
    }
}
