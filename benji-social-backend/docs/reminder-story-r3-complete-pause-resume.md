# Reminder Story R3: Complete, Pause, Resume, and Owner Listing

## Endpoints

| Method | Path | Request | Response |
| --- | --- | --- | --- |
| `GET` | `/api/v1/reminders?status=ACTIVE` | Optional `status` query parameter | `200 List<ReminderResponse>` |
| `POST` | `/api/v1/reminders/{id}/complete` | None | `200 ReminderResponse` |
| `POST` | `/api/v1/reminders/{id}/pause` | None | `200 ReminderResponse` |
| `POST` | `/api/v1/reminders/{id}/resume` | None | `200 ReminderResponse` |

All endpoints require authentication and use the authenticated `UserPrincipal`
ID as the reminder owner constraint.

## Complete

Completing a reminder sets `lastCompletedAt` to the current UTC time and changes
every `PENDING` `ReminderDue` row for the reminder to `COMPLETED`.

For recurring reminders, completion calculates the next due time from
`lastCompletedAt` using the configured interval and sets the reminder status to
`ACTIVE`. No new `ReminderDue` row is inserted; the R4 scheduler will materialize
one when appropriate.

For non-recurring reminders, completion sets the status to `COMPLETED` without
changing `nextDueAt`.

Cancelled reminders cannot be completed, and an already completed non-recurring
reminder cannot be completed again.

Pet Life Record integration is reserved for Story R6.

## Pause

Only an `ACTIVE` reminder can be paused. Pausing sets the reminder status to
`PAUSED` and leaves pending due rows unchanged.

## Resume

Only a `PAUSED` reminder can be resumed. Resuming sets the reminder status to
`ACTIVE` without recomputing or otherwise changing `nextDueAt`.

## Frontend Coordination

Frontend clients can list all reminders owned by the authenticated user with an
optional status filter and can trigger complete, pause, and resume actions using
the new endpoints.
