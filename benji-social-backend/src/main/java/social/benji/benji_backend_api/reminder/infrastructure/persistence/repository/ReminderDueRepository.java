package social.benji.benji_backend_api.reminder.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface ReminderDueRepository extends JpaRepository<ReminderDue, UUID> {

    List<ReminderDue> findByStatusAndDueAtLessThanEqualOrderByDueAtAsc(
            DueStatus status,
            OffsetDateTime now
    );

    List<ReminderDue> findByReminderIdAndStatus(UUID reminderId, DueStatus status);

    boolean existsByReminderIdAndDueAt(UUID reminderId, OffsetDateTime dueAt);

    List<ReminderDue> findByReminderId(UUID reminderId);
}
