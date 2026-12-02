package social.benji.benji_backend_api.reminder.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findByOwnerIdAndStatusOrderByNextDueAtAsc(UUID ownerId, ReminderStatus status);

    List<Reminder> findByPetIdAndStatusOrderByNextDueAtAsc(UUID petId, ReminderStatus status);

    List<Reminder> findByPetIdOrderByNextDueAtAsc(UUID petId);

    List<Reminder> findByOwnerIdOrderByNextDueAtAsc(UUID ownerId);

    List<Reminder> findByStatusAndNextDueAtLessThanEqual(ReminderStatus status, OffsetDateTime cutoff);

    Optional<Reminder> findByIdAndOwnerId(UUID id, UUID ownerId);
}
