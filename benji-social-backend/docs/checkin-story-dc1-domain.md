# Check-in Story DC1: Domain and Persistence

## Package Structure

```text
checkin/
  domain/
    entity/
      DailyCheckIn.java
      Symptom.java
    valueobject/
      AppetiteLevel.java
      EnergyLevel.java
      WaterIntakeLevel.java
      SymptomType.java
      SymptomSeverity.java
  infrastructure/
    persistence/
      repository/
        DailyCheckInRepository.java
        SymptomRepository.java
```

## Entities

### DailyCheckIn

- `UUID id`
- `UUID petId`
- `UUID ownerId`
- `LocalDate checkInDate`
- `AppetiteLevel appetite`
- `EnergyLevel energy`
- `WaterIntakeLevel waterIntake`
- `String notes`
- `OffsetDateTime createdAt`
- `OffsetDateTime updatedAt`
- `long version`

The unique constraint `(pet_id, check_in_date)` ensures at most one check-in per
pet per day.

### Symptom

- `UUID id`
- `UUID petId`
- `UUID ownerId`
- `UUID checkInId`
- `SymptomType type`
- `SymptomSeverity severity`
- `String notes`
- `OffsetDateTime recordedAt`
- `OffsetDateTime createdAt`
- `long version`

`checkInId` is stored as a UUID and has no JPA relationship to `DailyCheckIn`.
This loose coupling keeps the symptom entity independent.

## Enums

- `AppetiteLevel`: `GOOD`, `NORMAL`, `LOW`, `VERY_LOW`
- `EnergyLevel`: `GOOD`, `NORMAL`, `LOW`
- `WaterIntakeLevel`: `NORMAL`, `MORE_THAN_USUAL`, `LESS_THAN_USUAL`
- `SymptomType`: `VOMITING`, `DIARRHEA`, `COUGH`, `ITCHING`, `LIMPING`, `OTHER`
- `SymptomSeverity`: `MILD`, `MODERATE`, `SEVERE`

Liquibase changelogs for the check-in and symptom tables will be written by the
project owner.

CRUD, trend APIs, and Pet Life Record integration will be added in stories
DC2-DC4.
