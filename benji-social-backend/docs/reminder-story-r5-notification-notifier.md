# Reminder Story R5: Notification Notifier

## Notification API

| Method | Path | Response |
| --- | --- | --- |
| `GET` | `/api/v1/notifications` | Unread `List<NotificationResponse>` |
| `GET` | `/api/v1/notifications/all?page=0&size=20` | `Page<NotificationResponse>` |
| `PATCH` | `/api/v1/notifications/{id}/read` | `NotificationResponse` |

All endpoints use the authenticated `UserPrincipal` ID. Notification lookup by
ID also constrains the owner, preventing one user from reading another user's
notification.

## Notifier Scheduler

`ReminderNotificationScheduler` runs on a fixed delay configured by
`app.reminder.notification.fixed-delay-ms`, defaulting to 30,000 milliseconds.
It loads `PENDING` reminder due rows whose `dueAt` is at or before the current
UTC time and creates one in-app notification for each due row.

Notifications use type `REMINDER_DUE`, reference type `REMINDER_DUE`, and the
`ReminderDue` UUID as `referenceId`.

The scheduler does not deliver email or SMS.

## Atomicity and Failure Handling

Notification insertion and the due-row transition from `PENDING` to `NOTIFIED`
run in one `@Transactional` method. If notification insertion fails, the
transaction rolls back, the due row remains `PENDING`, and the next scheduler
run retries it. No separate retry loop is implemented.

If the related reminder cannot be found, the scheduler logs a warning, counts
the due row as skipped, and continues.

## Scope

Pet Life Record creation on reminder completion remains part of Story R6 and
is not implemented here.
