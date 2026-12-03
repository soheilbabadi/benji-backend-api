# Weight and Growth Story W2: Measurement CRUD API

## Endpoints

| Method | Path | Response |
| --- | --- | --- |
| `POST` | `/api/v1/pets/{petId}/weight-measurements` | `201 WeightMeasurementResponse` |
| `GET` | `/api/v1/pets/{petId}/weight-measurements?page=0&size=20` | `200 Page<WeightMeasurementResponse>` |
| `GET` | `/api/v1/pets/{petId}/weight-measurements/{id}` | `200 WeightMeasurementResponse` |
| `GET` | `/api/v1/pets/{petId}/weight-measurements/range?from=...&to=...` | `200 List<WeightMeasurementResponse>` |
| `PATCH` | `/api/v1/pets/{petId}/weight-measurements/{id}` | `200 WeightMeasurementResponse` |
| `DELETE` | `/api/v1/pets/{petId}/weight-measurements/{id}` | `204` |

All endpoints require authentication and verify pet ownership through
`PetService.requireOwnedPet(petId, callerId)`.

## Request Shapes

Create a measurement:

```json
{
  "weightKg": 12.35,
  "measuredAt": "2026-12-03T07:00:00Z",
  "notes": "After morning walk"
}
```

Update a measurement:

```json
{
  "weightKg": 12.40,
  "measuredAt": "2026-12-03T07:30:00Z",
  "notes": ""
}
```

`notes=""` clears the stored notes.

## Pet Weight Update Strategy

`PetRepository.findByIdAndOwnerId(petId, callerId)` loads the owned Pet.
`Pet.setCurrentWeightKg(weightKg)` updates its profile snapshot and
`PetRepository.save(pet)` persists it. Only a newly saved or updated measurement
that is latest updates the snapshot. Deleting the latest measurement recomputes
the snapshot from the newest remaining measurement.

If the latest measurement is deleted and no measurements remain, the Pet weight
snapshot is left unchanged rather than set to null.

## Duplicate Timestamp Behavior

Duplicate timestamps are allowed. If accidental duplicate submissions become a
concern, client-side idempotency keys should be added in a future story. The
current design does not reject two measurements with the same measuredAt value.

## Pet Life Record Integration

Create invokes `WeightLifeRecordCreator` after saving. Its
`@Transactional(propagation = Propagation.REQUIRES_NEW)` transaction creates a
`WEIGHT` Pet Life Record entry independently, so a Life Record failure does not
roll back the weight measurement. A runtime failure is logged and the weight
measurement response is still returned.

## Frontend Coordination

Frontend clients can create, paginate, range-filter, read, update, and delete
weight measurements. A successful create or update of the newest measurement
refreshes the Pet profile weight snapshot.
