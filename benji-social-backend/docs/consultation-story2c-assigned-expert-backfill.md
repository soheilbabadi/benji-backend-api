# Consultation assignedExpertId Backfill

## What changed

`Consultation.assignedExpertId` now stores the PostgreSQL `ExpertProfileEntity.id`
(expert profile ID), a UUID represented as a string. It does not store the expert's
user ID. Resolve the expert user with
`ExpertProfileJpaRepository.findById(UUID.fromString(assignedExpertId))` and
`ExpertProfileEntity.getUserId()`.

## Prerequisite

Story 2b migration must have completed, and all expert profiles must exist in
PostgreSQL before the Story 2c backfill is enabled.

## How to run

1. Set `app.migration.consultation-assigned-expert.enabled=true`.
2. Start the application once and review the migration summary and warning logs.
3. Set `app.migration.consultation-assigned-expert.enabled=false`.

## Pre-flight check

Run this in `mongosh`:

```javascript
db.consultations.countDocuments({ assignedExpertId: { $ne: null, $ne: "" } })
```

This returns the number of consultations with an assigned expert value. After
the backfill, the same count should remain because rows are updated, not deleted.

## Unresolved rows

Consultations whose old user ID has no matching PostgreSQL expert profile are
logged and skipped. The owner must investigate those rows manually.

## Idempotency

Re-running the backfill is safe. Rows already containing an existing expert
profile ID are skipped.

## Rollback

There is no automatic rollback. If reversal is needed, set
`assignedExpertId` back to the expert's user ID by joining Mongo consultation
records through the PostgreSQL `expert_profiles` table.
