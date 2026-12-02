package social.benji.benji_backend_api.reminder.application.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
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

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderMaterializationScheduler {

    private final ReminderRepository reminderRepository;
    private final ReminderDueRepository reminderDueRepository;

    @Value("${app.reminder.materialization.lookahead-hours:24}")
    private int lookaheadHours;

    @Value("${app.reminder.materialization.fixed-delay-ms:60000}")
    private long fixedDelayMs;

    @Scheduled(fixedDelayString = "${app.reminder.materialization.fixed-delay-ms:60000}")
    @Transactional
    public void materializeDueReminders() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime cutoff = now.plusHours(lookaheadHours);
        List<Reminder> activeDue = reminderRepository
                .findByStatusAndNextDueAtLessThanEqual(ReminderStatus.ACTIVE, cutoff);

        int inserted = 0;
        int skipped = 0;
        for (Reminder reminder : activeDue) {
            boolean exists = reminderDueRepository.existsByReminderIdAndDueAt(
                    reminder.getId(),
                    reminder.getNextDueAt());
            if (exists) {
                skipped++;
                continue;
            }

            ReminderDue due = new ReminderDue();
            due.setId(UUID.randomUUID());
            due.setReminderId(reminder.getId());
            due.setPetId(reminder.getPetId());
            due.setOwnerId(reminder.getOwnerId());
            due.setDueAt(reminder.getNextDueAt());
            due.setStatus(DueStatus.PENDING);
            due.setNotifiedAt(null);

            try {
                reminderDueRepository.save(due);
                inserted++;
            } catch (DataIntegrityViolationException e) {
                skipped++;
                log.debug(
                        "ReminderDue already exists for reminderId={} dueAt={}",
                        reminder.getId(),
                        reminder.getNextDueAt());
            }
        }

        log.info(
                "Reminder materialization: scanned={}, inserted={}, skipped={}",
                activeDue.size(),
                inserted,
                skipped);
    }
}
