package social.benji.benji_backend_api.reminder.application.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.reminder.api.dto.CreateReminderRequest;
import social.benji.benji_backend_api.reminder.api.dto.ReminderResponse;
import social.benji.benji_backend_api.reminder.api.dto.UpdateReminderRequest;
import social.benji.benji_backend_api.reminder.application.ReminderService;
import social.benji.benji_backend_api.reminder.domain.entity.Reminder;
import social.benji.benji_backend_api.reminder.domain.entity.ReminderDue;
import social.benji.benji_backend_api.reminder.domain.valueobject.DueStatus;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderSourceType;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderDueRepository;
import social.benji.benji_backend_api.reminder.infrastructure.persistence.repository.ReminderRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderServiceImpl implements ReminderService {

    private final ReminderRepository reminderRepository;
    private final ReminderDueRepository reminderDueRepository;
    private final PetService petService;
    private final ReminderRecordEntryCreator reminderRecordEntryCreator;

    @Override
    @Transactional
    public ReminderResponse create(UUID petId, CreateReminderRequest request, UUID callerId) {
        if (request == null) {
            throw new BenjiCustomException.ValidationException("Reminder request is required");
        }
        petService.requireOwnedPet(petId, callerId);
        validateRecurrence(request.isRecurring(), request.intervalValue(), request.intervalUnit());

        Reminder reminder = new Reminder();
        reminder.setId(UUID.randomUUID());
        reminder.setPetId(petId);
        reminder.setOwnerId(callerId);
        reminder.setType(request.type());
        reminder.setTitle(request.title());
        reminder.setDescription(request.description());
        reminder.setIntervalValue(request.intervalValue());
        reminder.setIntervalUnit(request.intervalUnit());
        reminder.setRecurring(request.isRecurring());
        reminder.setNextDueAt(request.nextDueAt());
        reminder.setLastCompletedAt(null);
        reminder.setStatus(ReminderStatus.ACTIVE);
        reminder.setSourceType(ReminderSourceType.MANUAL);
        reminder.setSourceId(null);

        return toResponse(reminderRepository.save(reminder));
    }

    @Override
    @Transactional(readOnly = true)
    public ReminderResponse getById(UUID reminderId, UUID callerId) {
        return toResponse(requireOwnedReminder(reminderId, callerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReminderResponse> listByPet(
            UUID petId,
            UUID callerId,
            ReminderStatus statusFilter) {
        petService.requireOwnedPet(petId, callerId);
        List<Reminder> reminders = statusFilter == null
                ? reminderRepository.findByPetIdOrderByNextDueAtAsc(petId)
                : reminderRepository.findByPetIdAndStatusOrderByNextDueAtAsc(petId, statusFilter);
        return reminders.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReminderResponse> listByOwner(UUID callerId, ReminderStatus statusFilter) {
        List<Reminder> reminders = statusFilter == null
                ? reminderRepository.findByOwnerIdOrderByNextDueAtAsc(callerId)
                : reminderRepository.findByOwnerIdAndStatusOrderByNextDueAtAsc(callerId, statusFilter);
        return reminders.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ReminderResponse update(
            UUID reminderId,
            UpdateReminderRequest request,
            UUID callerId) {
        if (request == null) {
            throw new BenjiCustomException.ValidationException("Reminder request is required");
        }
        Reminder reminder = requireOwnedReminder(reminderId, callerId);

        boolean effectiveIsRecurring = request.isRecurring() != null
                ? request.isRecurring()
                : reminder.isRecurring();
        Integer effectiveIntervalValue = effectiveIsRecurring
                ? request.intervalValue() != null
                    ? request.intervalValue()
                    : reminder.getIntervalValue()
                : request.intervalValue();
        IntervalUnit effectiveIntervalUnit = effectiveIsRecurring
                ? request.intervalUnit() != null
                    ? request.intervalUnit()
                    : reminder.getIntervalUnit()
                : request.intervalUnit();
        validateRecurrence(
                effectiveIsRecurring,
                effectiveIntervalValue,
                effectiveIntervalUnit);

        boolean nextDueAtChanged = request.nextDueAt() != null
                && !Objects.equals(reminder.getNextDueAt(), request.nextDueAt());

        if (request.title() != null) {
            reminder.setTitle(request.title());
        }
        if (request.description() != null) {
            reminder.setDescription(request.description());
        }
        reminder.setRecurring(effectiveIsRecurring);
        reminder.setIntervalValue(effectiveIntervalValue);
        reminder.setIntervalUnit(effectiveIntervalUnit);
        if (request.nextDueAt() != null) {
            reminder.setNextDueAt(request.nextDueAt());
        }

        if (nextDueAtChanged) {
            skipPendingDueRows(reminderId);
        }

        return toResponse(reminderRepository.save(reminder));
    }

    @Override
    @Transactional
    public ReminderResponse complete(UUID reminderId, UUID callerId) {
        Reminder reminder = requireOwnedReminder(reminderId, callerId);
        if (reminder.getStatus() == ReminderStatus.CANCELLED) {
            throw new BenjiCustomException.ValidationException(
                    "Cannot complete a cancelled reminder");
        }
        if (reminder.getStatus() == ReminderStatus.COMPLETED && !reminder.isRecurring()) {
            throw new BenjiCustomException.ValidationException(
                    "Reminder is already completed");
        }

        OffsetDateTime completedAt = OffsetDateTime.now(ZoneOffset.UTC);
        reminder.setLastCompletedAt(completedAt);
        completePendingDueRows(reminderId);

        if (reminder.isRecurring()) {
            reminder.setNextDueAt(nextDueAt(
                    completedAt,
                    reminder.getIntervalValue(),
                    reminder.getIntervalUnit()));
            reminder.setStatus(ReminderStatus.ACTIVE);
        } else {
            reminder.setStatus(ReminderStatus.COMPLETED);
        }

        Reminder savedReminder = reminderRepository.save(reminder);
        try {
            reminderRecordEntryCreator.createEntry(reminder, completedAt);
        } catch (RuntimeException e) {
            log.warn(
                    "Failed to create PetLifeRecordEntry for completed reminder id={}",
                    reminder.getId(),
                    e);
        }
        return toResponse(savedReminder);
    }

    @Override
    @Transactional
    public ReminderResponse pause(UUID reminderId, UUID callerId) {
        Reminder reminder = requireOwnedReminder(reminderId, callerId);
        if (reminder.getStatus() != ReminderStatus.ACTIVE) {
            throw new BenjiCustomException.ValidationException(
                    "Only active reminders can be paused");
        }
        reminder.setStatus(ReminderStatus.PAUSED);
        return toResponse(reminderRepository.save(reminder));
    }

    @Override
    @Transactional
    public ReminderResponse resume(UUID reminderId, UUID callerId) {
        Reminder reminder = requireOwnedReminder(reminderId, callerId);
        if (reminder.getStatus() != ReminderStatus.PAUSED) {
            throw new BenjiCustomException.ValidationException(
                    "Only paused reminders can be resumed");
        }
        reminder.setStatus(ReminderStatus.ACTIVE);
        return toResponse(reminderRepository.save(reminder));
    }

    @Override
    @Transactional
    public void cancel(UUID reminderId, UUID callerId) {
        Reminder reminder = requireOwnedReminder(reminderId, callerId);
        reminder.setStatus(ReminderStatus.CANCELLED);
        reminderRepository.save(reminder);
        skipPendingDueRows(reminderId);
    }

    private Reminder requireOwnedReminder(UUID reminderId, UUID callerId) {
        return reminderRepository.findByIdAndOwnerId(reminderId, callerId)
                .orElseThrow(() -> new BenjiCustomException.ResourceNotFoundException(
                        "Reminder not found"));
    }

    private void validateRecurrence(
            boolean isRecurring,
            Integer intervalValue,
            IntervalUnit intervalUnit) {
        if (isRecurring && (intervalValue == null || intervalUnit == null)) {
            throw new BenjiCustomException.ValidationException(
                    "Recurring reminders require intervalValue and intervalUnit");
        }
        if (!isRecurring && (intervalValue != null || intervalUnit != null)) {
            throw new BenjiCustomException.ValidationException(
                    "Non-recurring reminders cannot define intervalValue or intervalUnit");
        }
    }

    private void skipPendingDueRows(UUID reminderId) {
        List<ReminderDue> pendingDueRows = reminderDueRepository
                .findByReminderIdAndStatus(reminderId, DueStatus.PENDING);
        pendingDueRows.forEach(due -> due.setStatus(DueStatus.SKIPPED));
        reminderDueRepository.saveAll(pendingDueRows);
    }

    private void completePendingDueRows(UUID reminderId) {
        List<ReminderDue> pendingDueRows = reminderDueRepository
                .findByReminderIdAndStatus(reminderId, DueStatus.PENDING);
        pendingDueRows.forEach(due -> due.setStatus(DueStatus.COMPLETED));
        reminderDueRepository.saveAll(pendingDueRows);
    }

    private OffsetDateTime nextDueAt(
            OffsetDateTime completedAt,
            Integer intervalValue,
            IntervalUnit intervalUnit) {
        if (intervalValue == null || intervalUnit == null) {
            throw new BenjiCustomException.ValidationException(
                    "Recurring reminder interval is incomplete");
        }
        return switch (intervalUnit) {
            case DAYS -> completedAt.plusDays(intervalValue);
            case WEEKS -> completedAt.plusWeeks(intervalValue);
            case MONTHS -> completedAt.plusMonths(intervalValue);
            case YEARS -> completedAt.plusYears(intervalValue);
        };
    }

    private ReminderResponse toResponse(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getPetId(),
                reminder.getOwnerId(),
                reminder.getType(),
                reminder.getTitle(),
                reminder.getDescription(),
                reminder.getIntervalValue(),
                reminder.getIntervalUnit(),
                reminder.isRecurring(),
                reminder.getNextDueAt(),
                reminder.getLastCompletedAt(),
                reminder.getStatus(),
                reminder.getSourceType(),
                reminder.getSourceId(),
                reminder.getCreatedAt(),
                reminder.getUpdatedAt());
    }
}
