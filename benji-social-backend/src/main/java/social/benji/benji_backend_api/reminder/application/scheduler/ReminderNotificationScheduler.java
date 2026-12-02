package social.benji.benji_backend_api.reminder.application.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.reminder.domain.entity.Notification;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.NotificationType;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.NotificationRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderDueRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderNotificationScheduler {

    private final ReminderDueRepository reminderDueRepository;
    private final NotificationRepository notificationRepository;
    private final ReminderRepository reminderRepository;

    @Scheduled(fixedDelayString = "${app.reminder.notification.fixed-delay-ms:30000}")
    @Transactional
    public void notifyDueReminders() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<ReminderDue> pendingDue = reminderDueRepository
                .findByStatusAndDueAtLessThanEqualOrderByDueAtAsc(DueStatus.PENDING, now);

        int notified = 0;
        int skipped = 0;
        for (ReminderDue due : pendingDue) {
            Optional<Reminder> reminderOpt = reminderRepository.findById(due.getReminderId());
            if (reminderOpt.isEmpty()) {
                skipped++;
                log.warn(
                        "Cannot notify missing reminder: reminderId={}, reminderDueId={}",
                        due.getReminderId(),
                        due.getId());
                continue;
            }

            Reminder reminder = reminderOpt.get();
            String title = "Reminder: " + reminder.getTitle();
            String body = buildBody(reminder, due);

            Notification notification = new Notification();
            notification.setId(UUID.randomUUID());
            notification.setUserId(due.getOwnerId());
            notification.setType(NotificationType.REMINDER_DUE);
            notification.setTitle(title);
            notification.setBody(body);
            notification.setReferenceType("REMINDER_DUE");
            notification.setReferenceId(due.getId());
            notification.setRead(false);
            notificationRepository.save(notification);

            due.setStatus(DueStatus.NOTIFIED);
            due.setNotifiedAt(now);
            reminderDueRepository.save(due);
            notified++;
        }

        log.info(
                "Reminder notification: scanned={}, notified={}, skipped={}",
                pendingDue.size(),
                notified,
                skipped);
    }

    private String buildBody(Reminder reminder, ReminderDue due) {
        if (reminder.getDescription() != null && !reminder.getDescription().isBlank()) {
            return reminder.getDescription() + " (due " + due.getDueAt() + ")";
        }
        return "Due " + due.getDueAt() + " for " + reminder.getType();
    }
}
