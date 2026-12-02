# Care Plan Story CP1: Domain and Persistence

## Package Structure

```text
careplan/
  domain/
    entity/
      CarePlan.java
      CarePlanItem.java
      PetCarePlan.java
      PetCarePlanItem.java
    valueobject/
      PetSpecies.java
      AgeGroup.java
      CarePlanStatus.java
  infrastructure/
    persistence/
      repository/
        CarePlanRepository.java
        PetCarePlanRepository.java
        PetCarePlanItemRepository.java
```

## Entities

### CarePlan

- `UUID id`
- `String name`
- `String description`
- `PetSpecies species`
- `AgeGroup ageGroup`
- `boolean isActive`
- `OffsetDateTime createdAt`
- `OffsetDateTime updatedAt`
- `long version`
- `List<CarePlanItem> items`

### CarePlanItem

- `UUID id`
- `CarePlan carePlan`
- `ReminderType type`
- `String title`
- `String description`
- `Integer intervalValue`
- `IntervalUnit intervalUnit`
- `int sortOrder`
- `OffsetDateTime createdAt`

### PetCarePlan

- `UUID id`
- `UUID petId`
- `UUID ownerId`
- `UUID carePlanId`
- `CarePlanStatus status`
- `OffsetDateTime activatedAt`
- `OffsetDateTime deactivatedAt`
- `OffsetDateTime createdAt`
- `OffsetDateTime updatedAt`
- `long version`

### PetCarePlanItem

- `UUID id`
- `UUID petCarePlanId`
- `UUID carePlanItemId`
- `UUID reminderId`
- `OffsetDateTime createdAt`

## Enums

- `PetSpecies`: `DOG`, `CAT`, `BOTH`
- `AgeGroup`: `PUPPY`, `ADULT`, `SENIOR`, `ALL`
- `CarePlanStatus`: `ACTIVE`, `DEACTIVATED`

`ReminderType` and `IntervalUnit` are reused from the reminder module rather
than duplicated.

`PetCarePlanItem` stores `reminderId` as a UUID for loose coupling and has no
JPA relationship to the Reminder entity.

Liquibase changelogs for the care plan tables will be written by the project
owner.

Controllers, services, DTOs, and seed data will be added in stories CP2-CP5.
