# Care Plan Story CP3: Activation and Deactivation

## Activation Flow

1. Verify that the authenticated user owns the target pet.
2. Load an active care-plan template.
3. Reject activation if the pet already has the same template active.
4. Create and save a `PetCarePlan` with `ACTIVE` status.
5. Create one recurring `Reminder` for every `CarePlanItem`.
6. Create and save one `PetCarePlanItem` linking each generated reminder to
   the activation and template item.
7. Store the activation-item ID in the reminder's `sourceId`.

Generated reminders:

- use `sourceType = CARE_PLAN`;
- start with `nextDueAt` equal to the activation time for immediate
  materialization;
- use `status = ACTIVE`;
- are recurring with the template item's interval.

## Idempotency

A second activation of the same care-plan template for the same pet is
rejected while an `ACTIVE` `PetCarePlan` already exists.

## Deactivation

Deactivation verifies ownership, changes the pet care plan to `DEACTIVATED`,
records `deactivatedAt`, and changes every linked reminder to `CANCELLED`.

## Endpoints

| Method | Path | Response |
| --- | --- | --- |
| `POST` | `/api/v1/pets/{petId}/care-plans/{carePlanId}/activate` | `201 PetCarePlanResponse` |
| `GET` | `/api/v1/pets/{petId}/care-plans` | `200 List<PetCarePlanResponse>` |
| `GET` | `/api/v1/pet-care-plans/{id}` | `200 PetCarePlanResponse` |
| `DELETE` | `/api/v1/pet-care-plans/{id}` | `204` |

All endpoints require authentication and derive ownership from `UserPrincipal`.

## Frontend Coordination

Frontend clients can activate a template for an owned pet, view activation
history, inspect one activation, and deactivate it without physically deleting
the activation.
