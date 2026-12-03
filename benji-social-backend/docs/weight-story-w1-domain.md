# Weight and Growth Story W1: Domain and Persistence

## Package Structure

```text
weight/
  domain/
    entity/
      WeightMeasurement.java
  infrastructure/
    persistence/
      repository/
        WeightMeasurementRepository.java
```

## Entity

### WeightMeasurement

- `UUID id`
- `UUID petId`
- `UUID ownerId`
- `BigDecimal weightKg`
- `OffsetDateTime measuredAt`
- `String notes`
- `OffsetDateTime createdAt`
- `long version`

The entity stores each pet weight measurement independently and uses UTC
`OffsetDateTime` values.

## Repository Methods

- `findByPetIdOrderByMeasuredAtDesc(UUID petId)`
- `findByPetIdOrderByMeasuredAtDesc(UUID petId, Pageable pageable)`
- `findByIdAndOwnerId(UUID id, UUID ownerId)`
- `findTopByPetIdOrderByMeasuredAtDesc(UUID petId)`
- `findByPetIdAndMeasuredAtBetweenOrderByMeasuredAtAsc(UUID petId, OffsetDateTime from, OffsetDateTime to)`
- `existsByPetIdAndMeasuredAt(UUID petId, OffsetDateTime measuredAt)`

Liquibase changelogs for `weight_measurements` will be written by the project
owner.

CRUD APIs, chart aggregation, and Pet Life Record integration will be added in
stories W2-W4.
