# Care Plan Module Summary

## Overview

- **CP1** defines care-plan template and activation persistence.
- **CP2** provides administrator template CRUD and authenticated active-template listing.
- **CP3** activates templates for owned pets, creates linked reminders, and deactivates plans.
- **CP4** provides six disabled-by-default Java seed templates.

## Entity Relationships

```text
CarePlan (1) -> (N) CarePlanItem
CarePlan (1) -> (N) PetCarePlan (activation)
PetCarePlan (1) -> (N) PetCarePlanItem
PetCarePlanItem (N) -> (1) Reminder (loose UUID link)
```

## API Summary

| Method | Path | Access |
| --- | --- | --- |
| `POST` | `/api/v1/care-plans` | Admin |
| `PATCH` | `/api/v1/care-plans/{id}` | Admin |
| `GET` | `/api/v1/care-plans/{id}` | Authenticated |
| `GET` | `/api/v1/care-plans?species=DOG&ageGroup=ADULT` | Authenticated |
| `DELETE` | `/api/v1/care-plans/{id}` | Admin, soft delete |
| `POST` | `/api/v1/pets/{petId}/care-plans/{templateId}/activate` | Owner |
| `GET` | `/api/v1/pets/{petId}/care-plans` | Owner |
| `GET` | `/api/v1/pet-care-plans/{id}` | Owner or admin |
| `DELETE` | `/api/v1/pet-care-plans/{id}` | Owner, deactivation |

## Seed Templates

The Java seed initializer can create:

1. Puppy Starter Plan
2. Adult Dog Wellness
3. Senior Dog Care
4. Kitten Starter Plan
5. Adult Cat Wellness
6. Senior Cat Care

The initializer is protected by:

```yaml
app:
  careplan:
    seed:
      enabled: false
```

To seed staging, set the property to `true`, restart the application, verify
the templates exist, and then set it back to `false`. The initializer creates no
additional templates when at least one care-plan row already exists.

To verify, call `GET /api/v1/care-plans` as an authenticated user. A clean
seeded environment should return the six templates.

## Activation

A user calls:

```text
POST /api/v1/pets/{petId}/care-plans/{templateId}/activate
```

Activation creates one recurring Reminder per care-plan item. Because every
generated reminder starts with `nextDueAt` equal to the activation time, the
materialization scheduler can pick it up within its 60-second cycle and the
notification scheduler can notify within 30 seconds more.

Care-plan reminders use `sourceType=CARE_PLAN`. Their `sourceId` references the
generated `PetCarePlanItem.id`.

## Deactivation

Deactivation changes the `PetCarePlan` status to `DEACTIVATED`, records its
deactivation time, and changes every linked Reminder to `CANCELLED`.

## Known Limitation

An age-only template query is not supported. Supplying `ageGroup` without
`species` returns a validation error.
