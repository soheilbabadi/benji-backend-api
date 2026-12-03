package social.benji.benji_backend_api.reminder;

import org.junit.jupiter.api.Test;
import social.benji.benji_backend_api.reminder.application.scheduler.ReminderNotificationScheduler;
import social.benji.benji_backend_api.reminder.domain.entity.Notification;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.NotificationType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.NotificationRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderDueRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ReminderNotificationSchedulerTest {
    @Test
    void notifiesDueReminderAndMarksDueNotified() {
        ReminderDueRepository dueRepository = mock(ReminderDueRepository.class);
        NotificationRepository notificationRepository = mock(NotificationRepository.class);
        ReminderRepository reminderRepository = mock(ReminderRepository.class);
        UUID reminderId = UUID.randomUUID(), ownerId = UUID.randomUUID();
        Reminder reminder = new Reminder();
        reminder.setId(reminderId);
        reminder.setOwnerId(ownerId);
        reminder.setTitle("Vet visit");
        reminder.setDescription("Bring records");
        reminder.setType(ReminderType.VET_VISIT);
        ReminderDue due = new ReminderDue();
        due.setId(UUID.randomUUID());
        due.setReminderId(reminderId);
        due.setOwnerId(ownerId);
        due.setDueAt(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1));
        due.setStatus(DueStatus.PENDING);
        when(dueRepository.findByStatusAndDueAtLessThanEqualOrderByDueAtAsc(eq(DueStatus.PENDING), any()))
                .thenReturn(List.of(due));
        when(reminderRepository.findById(reminderId)).thenReturn(Optional.of(reminder));

        ReminderNotificationScheduler scheduler =
                new ReminderNotificationScheduler(dueRepository, notificationRepository, reminderRepository);
        scheduler.notifyDueReminders();

        assertThat(due.getStatus()).isEqualTo(DueStatus.NOTIFIED);
        assertThat(due.getNotifiedAt()).isNotNull();
        verify(notificationRepository).save(argThat((Notification notification) ->
                notification.getType() == NotificationType.REMINDER_DUE
                        && notification.getTitle().equals("Reminder: Vet visit")
                        && notification.getBody().startsWith("Bring records (due ")
                        && notification.getReferenceId().equals(due.getId())
                        && !notification.isRead()));
        verify(dueRepository).save(due);
    }

    @Test
    void missingReminderIsSkippedWithoutNotification() {
        ReminderDueRepository dueRepository = mock(ReminderDueRepository.class);
        NotificationRepository notificationRepository = mock(NotificationRepository.class);
        ReminderRepository reminderRepository = mock(ReminderRepository.class);
        ReminderDue due = new ReminderDue();
        due.setId(UUID.randomUUID());
        due.setReminderId(UUID.randomUUID());
        due.setStatus(DueStatus.PENDING);
        due.setDueAt(OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(1));
        when(dueRepository.findByStatusAndDueAtLessThanEqualOrderByDueAtAsc(eq(DueStatus.PENDING), any()))
                .thenReturn(List.of(due));
        when(reminderRepository.findById(due.getReminderId())).thenReturn(Optional.empty());

        new ReminderNotificationScheduler(dueRepository, notificationRepository, reminderRepository)
                .notifyDueReminders();

        verifyNoInteractions(notificationRepository);
        verify(dueRepository, never()).save(any());
        assertThat(due.getStatus()).isEqualTo(DueStatus.PENDING);
    }
}
