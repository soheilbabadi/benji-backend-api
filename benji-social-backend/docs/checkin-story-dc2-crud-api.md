# Check-in Story DC2: Daily Check-in CRUD API

## Endpoints

| Method | Path | Response |
| --- | --- | --- |
| `POST` | `/api/v1/pets/{petId}/check-ins` | `201 DailyCheckInResponse` |
| `GET` | `/api/v1/pets/{petId}/check-ins/today` | `200 DailyCheckInResponse` |
| `GET` | `/api/v1/pets/{petId}/check-ins/{id}` | `200 DailyCheckInResponse` |
| `GET` | `/api/v1/pets/{petId}/check-ins?page=0&size=20` | `200 Page<DailyCheckInResponse>` |
| `GET` | `/api/v1/pets/{petId}/check-ins/range?from=...&to=...` | `200 List<DailyCheckInResponse>` |
| `PATCH` | `/api/v1/pets/{petId}/check-ins/{id}` | `200 DailyCheckInResponse` |
| `DELETE` | `/api/v1/pets/{petId}/check-ins/{id}` | `204` |

All endpoints require authentication and verify ownership of the pet.

## Request and Response Shapes

Create:

```json
{
  "appetite": "GOOD",
  "energy": "NORMAL",
  "waterIntake": "NORMAL",
  "notes": "Eating normally"
}
```

Update:

```json
{
  "appetite": "LOW",
  "energy": "LOW",
  "waterIntake": "LESS_THAN_USUAL",
  "notes": ""
}
```

An empty update notes value clears notes to `null`.

## Today and Uniqueness

The server always sets `checkInDate` to `LocalDate.now(ZoneOffset.UTC)`.
Clients cannot submit a custom date.

The service rejects a second check-in for the pet and UTC date with
`A check-in already exists for today`. The database unique constraint on
`(pet_id, check_in_date)` provides a second enforcement layer.

## Delete Behavior

Deleting a check-in hard-deletes the `DailyCheckIn` row only. Existing symptoms
remain unchanged with their UUID `checkInId` reference, because there is no JPA
foreign key relationship to delete or cascade.

## Frontend Coordination

Frontend clients can create today's check-in, retrieve today or a specific
check-in, paginate history, filter by LocalDate range, partially update fields,
and hard-delete a check-in.
