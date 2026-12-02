# Reminder Story R1: Domain and Persistence

## Package Structure

```text
reminder/
  domain/
    entity/
      Reminder.java
      ReminderDue.java
      Notification.java
    valueobject/
      ReminderType.java
      ReminderStatus.java
      IntervalUnit.java
      DueStatus.java
      NotificationType.java
      ReminderSourceType.java
  infrastructure/
    persistence/
      repository/
        ReminderRepository.java
        ReminderDueRepository.java
        NotificationRepository.java
```

## Entities

### Reminder

- `UUID id`
- `UUID petId`
- `UUID ownerId`
- `ReminderType type`
- `String title`
- `String description`
- `Integer intervalValue`
- `IntervalUnit intervalUnit`
- `boolean isRecurring`
- `OffsetDateTime nextDueAt`
- `OffsetDateTime lastCompletedAt`
- `ReminderStatus status`
- `ReminderSourceType sourceType`
- `UUID sourceId`
- `OffsetDateTime createdAt`
- `OffsetDateTime updatedAt`
- `long version`

### ReminderDue

- `UUID id`
- `UUID reminderId`
- `UUID petId`
- `UUID ownerId`
- `OffsetDateTime dueAt`
- `DueStatus status`
- `OffsetDateTime notifiedAt`
- `OffsetDateTime createdAt`

### Notification

- `UUID id`
- `UUID userId`
- `NotificationType type`
- `String title`
- `String body`
- `String referenceType`
- `UUID referenceId`
- `boolean isRead`
- `OffsetDateTime createdAt`

## Enums

- `ReminderType`: `VACCINATION`, `DEWORMING`, `MEDICATION`, `GROOMING`, `VET_VISIT`, `WEIGHT_CHECK`, `FOOD_CHANGE`, `CUSTOM`
- `ReminderStatus`: `ACTIVE`, `PAUSED`, `COMPLETED`, `CANCELLED`
- `IntervalUnit`: `DAYS`, `WEEKS`, `MONTHS`, `YEARS`
- `DueStatus`: `PENDING`, `NOTIFIED`, `COMPLETED`, `SKIPPED`
- `NotificationType`: `REMINDER_DUE`
- `ReminderSourceType`: `MANUAL`, `CARE_PLAN`, `VACCINATION`, `MEDICATION`

Liquibase changelogs for `reminders`, `reminder_due`, and `notifications` will be written by the project owner.

Scheduler classes and services will be added in stories R2-R6.
