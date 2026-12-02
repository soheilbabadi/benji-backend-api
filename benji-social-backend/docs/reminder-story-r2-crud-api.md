# Reminder Story R2: CRUD API

## Endpoints

| Method | Path | Request | Response |
| --- | --- | --- | --- |
| `POST` | `/api/v1/pets/{petId}/reminders` | `CreateReminderRequest` | `201 ReminderResponse` |
| `GET` | `/api/v1/pets/{petId}/reminders?status=ACTIVE` | Optional `status` query parameter | `200 List<ReminderResponse>` |
| `GET` | `/api/v1/reminders/{id}` | None | `200 ReminderResponse` |
| `PATCH` | `/api/v1/reminders/{id}` | `UpdateReminderRequest` | `200 ReminderResponse` |
| `DELETE` | `/api/v1/reminders/{id}` | None | `204` |

### CreateReminderRequest

```json
{
  "type": "VACCINATION",
  "title": "Annual vaccination",
  "description": "Optional details",
  "intervalValue": 1,
  "intervalUnit": "YEARS",
  "isRecurring": true,
  "nextDueAt": "2027-01-15T10:00:00Z"
}
```

Recurring reminders require both `intervalValue` and `intervalUnit`. Non-recurring
reminders require both fields to be absent.

### UpdateReminderRequest

```json
{
  "title": "Updated title",
  "description": "Updated details",
  "intervalValue": 6,
  "intervalUnit": "MONTHS",
  "isRecurring": true,
  "nextDueAt": "2027-07-15T10:00:00Z"
}
```

All update fields are optional. Only title, description, recurrence fields, and
`nextDueAt` are mutable.

### ReminderResponse

```json
{
  "id": "UUID",
  "petId": "UUID",
  "ownerId": "UUID",
  "type": "VACCINATION",
  "title": "Annual vaccination",
  "description": "Optional details",
  "intervalValue": 1,
  "intervalUnit": "YEARS",
  "isRecurring": true,
  "nextDueAt": "2027-01-15T10:00:00Z",
  "lastCompletedAt": null,
  "status": "ACTIVE",
  "sourceType": "MANUAL",
  "sourceId": null,
  "createdAt": "ISO-8601 timestamp",
  "updatedAt": "ISO-8601 timestamp"
}
```

## Authorization

The authenticated `UserPrincipal` supplies the caller ID. Pet-scoped operations
use `PetService.requireOwnedPet(petId, ownerId)`. Reminder operations use
`ReminderRepository.findByIdAndOwnerId(id, callerId)`, so only an owner can read,
update, or cancel a reminder.

## Scope

Complete, pause, and resume operations are not included in this story. No
schedulers, due materialization, or notification delivery are added.

Changing `nextDueAt` marks every `PENDING` `ReminderDue` row for that reminder as
`SKIPPED`. Cancelling a reminder also marks its pending due rows as `SKIPPED`.

## Frontend Coordination

Frontend clients can use these new endpoints to create, list by pet, retrieve,
patch, and cancel reminders.
