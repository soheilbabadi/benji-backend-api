package social.benji.benji_backend_api.reminder;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import social.benji.benji_backend_api.reminder.application.scheduler.ReminderMaterializationScheduler;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderDueRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReminderSchedulerTest {
    @Test
    void materializesOnlyMissingRowsAndSkipsExistingOrDuplicate() {
        ReminderRepository reminderRepository = mock(ReminderRepository.class);
        ReminderDueRepository dueRepository = mock(ReminderDueRepository.class);
        Reminder existing = reminder(UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC).plusHours(1));
        Reminder missing = reminder(UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC));
        Reminder duplicate = reminder(UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC).plusHours(2));
        when(reminderRepository.findByStatusAndNextDueAtLessThanEqual(eq(ReminderStatus.ACTIVE), any()))
                .thenReturn(List.of(existing, missing, duplicate));
        when(dueRepository.existsByReminderIdAndDueAt(existing.getId(), existing.getNextDueAt())).thenReturn(true);
        when(dueRepository.save(any(ReminderDue.class))).thenAnswer(invocation -> {
            ReminderDue due = invocation.getArgument(0);
            if (due.getReminderId().equals(duplicate.getId())) {
                throw new DataIntegrityViolationException("duplicate");
            }
            return due;
        });
        ReminderMaterializationScheduler scheduler =
                new ReminderMaterializationScheduler(reminderRepository, dueRepository);

        scheduler.materializeDueReminders();

        verify(dueRepository, never()).save(argThat(due ->
                due.getReminderId().equals(existing.getId())));
        verify(dueRepository).save(argThat(due ->
                due.getReminderId().equals(missing.getId()) && due.getStatus() == DueStatus.PENDING));
        verify(dueRepository).save(argThat(due ->
                due.getReminderId().equals(duplicate.getId())));
    }

    private Reminder reminder(UUID id, OffsetDateTime dueAt) {
        Reminder reminder = new Reminder();
        reminder.setId(id);
        reminder.setPetId(UUID.randomUUID());
        reminder.setOwnerId(UUID.randomUUID());
        reminder.setTitle("Reminder");
        reminder.setNextDueAt(dueAt);
        return reminder;
    }
}
