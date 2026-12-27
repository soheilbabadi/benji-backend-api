# Reminder Story R4: Materialization Scheduler

## Scheduler

`ReminderMaterializationScheduler` runs on a fixed delay configured by
`app.reminder.materialization.fixed-delay-ms`, defaulting to 60,000 milliseconds.
It reads the configured `lookahead-hours`, defaulting to 24 hours.

Scheduling is already enabled globally by `@EnableScheduling` on

`BenjiBackendApiApplication`.

## Materialization Window

On each run, the scheduler calculates the current UTC time and a cutoff equal to
the current time plus the configured lookahead window. It loads reminders with
`ACTIVE` status whose `nextDueAt` is at or before that cutoff.

For a reminder without an existing due row at the same `nextDueAt`, the scheduler
creates one `ReminderDue` row with:

- the reminder, pet, and owner identifiers;
- `dueAt` copied from the reminder's `nextDueAt`;
- status `PENDING`;
- a null `notifiedAt`.

## Idempotency

The scheduler first calls `existsByReminderIdAndDueAt` to avoid creating a
duplicate. In a multi-instance deployment, that check reduces but cannot fully
eliminate check-then-insert races. The database unique constraint on
`(reminder_id, due_at)` is the final guard; a resulting
`DataIntegrityViolationException` is logged at debug level and the row is
treated as skipped.

Each run logs the number of reminders scanned, due rows inserted, and reminders
skipped.

## Exclusions

The scheduler does not:

- send notifications;
- modify existing `ReminderDue` rows;
- change the status or `nextDueAt` of `Reminder`;
- create Pet Life Record entries.

Story R5 will add the notification scheduler that reads `PENDING`
`ReminderDue` rows.

## Configuration

```yaml
app:
  reminder:
    materialization:
      lookahead-hours: 24
      fixed-delay-ms: 60000
```
