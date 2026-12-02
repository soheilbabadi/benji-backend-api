# Care Plan Story CP2: Template API

## Endpoints

| Method | Path | Role | Response |
| --- | --- | --- | --- |
| `POST` | `/api/v1/care-plans` | `ADMIN` | `201 CarePlanTemplateResponse` |
| `PATCH` | `/api/v1/care-plans/{id}` | `ADMIN` | `200 CarePlanTemplateResponse` |
| `GET` | `/api/v1/care-plans/{id}` | Authenticated | `200 CarePlanTemplateResponse` |
| `GET` | `/api/v1/care-plans?species=DOG&ageGroup=ADULT` | Authenticated | Active template list |
| `DELETE` | `/api/v1/care-plans/{id}` | `ADMIN` | `204` |

Template mutation endpoints require administrator access. Template retrieval
and active-template listing require an authenticated user.

## Filter Expansion

Species filters include universal templates:

- `DOG` → `DOG`, `BOTH`
- `CAT` → `CAT`, `BOTH`
- `BOTH` → `BOTH`

Age filters include universal age templates:

- `PUPPY` → `PUPPY`, `ALL`
- `ADULT` → `ADULT`, `ALL`
- `SENIOR` → `SENIOR`, `ALL`
- `ALL` → `ALL`

When no filters are provided, all active templates are returned. An age-group
filter requires a species filter.

## Soft Delete

Deleting a template sets `isActive=false`. It does not physically remove the
template or change existing `PetCarePlan` activations.

Care-plan activation, deactivation, Reminder creation, and seed data remain
future CP3 and CP4 work.

## Frontend Coordination

Frontend clients can now create and manage templates in administrator surfaces
and list applicable active templates for authenticated users.
