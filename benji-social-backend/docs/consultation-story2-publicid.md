# Consultation Story 2 - publicId

## Purpose

`Consultation.publicId` is a UUID-formatted String external identifier for cross-store references. MongoDB ObjectId remains the internal Mongo identifier and must not appear in Consultation API responses.

Spring Data MongoDB creates the unique `publicId` index declared by `@Indexed(unique = true)`.

## Backfill

The project owner should run the backfill on staging with the application property enabled:

```yaml
app:
  migration:
    consultation-public-id:
      enabled: true
```

Start the application once, verify the backfill log summary, then set the property back to `false` and restart or redeploy the application with the disabled value.

The runner is `ConsultationPublicIdBackfillRunner`. It is conditionally enabled only when `app.migration.consultation-public-id.enabled=true`.

## Pre-flight check before enabling backfill on production

Run this mongosh query before enabling the backfill:

```javascript
db.consultations.aggregate([
  {$group: {_id: "$publicId", count: {$sum: 1}}},
  {$match: {_id: {$ne: null}, count: {$gt: 1}}}
])
```

The expected result is empty. If it is not empty, resolve duplicates manually before enabling the backfill.

The unique index on `publicId` is created by Spring Data MongoDB at application startup. If duplicates exist, startup will fail; this is intentional and protects data integrity.

MongoDB allows multiple null values in a unique index, so the index can be created safely before the backfill runs.

## Verification

Count documents with a null `publicId`:

```javascript
db.consultations.countDocuments({ publicId: null })
```

The result must be zero after the backfill.

Count distinct `publicId` values:

```javascript
db.consultations.distinct("publicId").length
```

This result must equal the total consultation document count:

```javascript
db.consultations.countDocuments({})
```

## Rollback

The `publicId` field can remain in existing MongoDB documents. No document-field rollback is necessary.
