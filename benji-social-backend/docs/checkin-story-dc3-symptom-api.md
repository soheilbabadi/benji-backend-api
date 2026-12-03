# Check-in Story DC3: Symptom API and Trend

## Endpoints

| Method | Path | Response |
| --- | --- | --- |
| `POST` | `/api/v1/pets/{petId}/symptoms` | `201 SymptomResponse` |
| `GET` | `/api/v1/pets/{petId}/symptoms/{id}` | `200 SymptomResponse` |
| `GET` | `/api/v1/pets/{petId}/symptoms?type=VOMITING&page=0&size=20` | `200 Page<SymptomResponse>` |
| `GET` | `/api/v1/pets/{petId}/symptoms/range?from=...&to=...` | `200 List<SymptomResponse>` |
| `GET` | `/api/v1/pets/{petId}/symptoms/by-check-in/{checkInId}` | `200 List<SymptomResponse>` |
| `PATCH` | `/api/v1/pets/{petId}/symptoms/{id}` | `200 SymptomResponse` |
| `DELETE` | `/api/v1/pets/{petId}/symptoms/{id}` | `204` |
| `GET` | `/api/v1/pets/{petId}/symptoms/trend?from=...&to=...&period=DAILY` | `200 SymptomTrendResponse` |

All endpoints require authentication and verify pet ownership.

## Request and Response Shapes

Create:

```json
{
  "checkInId": "UUID",
  "type": "VOMITING",
  "severity": "MODERATE",
  "notes": "After food",
  "recordedAt": "2026-12-03T08:00:00Z"
}
```

Update fields are optional. An empty notes value clears notes to `null`.
Supplying `checkInId` updates or adds the loose check-in link; omitting it
leaves the existing link unchanged.

## Check-in Validation

When `checkInId` is supplied, it must exist and belong to the caller. It must
also belong to the same pet as the symptom. Invalid references return validation
errors.

## Trend Aggregation

The service reuses `weight.domain.valueobject.ChartPeriod`:

- `DAILY`: UTC midnight of the recorded date.
- `WEEKLY`: UTC midnight on the ISO Monday.
- `MONTHLY`: UTC midnight on the first day of the month.

Period labels use `yyyy-MM-dd`, `yyyy-Www`, or `yyyy-MM`. Points are sorted by
period start and then symptom type name. Totals are computed across all matching
symptoms. The top three symptom types are ranked by descending count, with
fewer types returned when fewer exist.

The trend range cannot exceed one year.

## DC4 Scope

Pet Life Record integration for severe symptoms remains in Story DC4 and is not
implemented here.

## Frontend Coordination

Frontend clients can create, filter, range-list, link, update, delete, and trend
symptoms. Trends expose type counts, the three most frequent types, and
period/type points for chart rendering.
