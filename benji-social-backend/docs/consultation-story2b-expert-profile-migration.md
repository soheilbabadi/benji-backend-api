# Story 2b - ExpertProfile Migration (MongoDB -> PostgreSQL)

## What is migrating

This story migrates expert profile runtime reads/writes from MongoDB collection `expert_profiles` to PostgreSQL tables:

- `expert_profiles`
- `expert_specialties` (join table)
- `expert_specialty_lookup` (lookup table, pre-seeded)

Mongo `expert_profiles` documents remain untouched during this story for migration safety and rollback safety.

## Prerequisites

Owner responsibility before running migration:

1. The consultation Liquibase schema changelogs for `expert_profiles`, `expert_specialties`, `expert_specialty_lookup`, and `expert_verification_status` must already be applied.
2. Starter specialty codes must already be seeded in `expert_specialty_lookup` via the separate seed changelog.

## How to run the migration

1. Verify PostgreSQL tables exist.
2. Verify specialty lookup seed rows exist:

```sql
SELECT code FROM expert_specialty_lookup ORDER BY code;
```

3. Set configuration:

```yaml
app:
  migration:
    expert-profile:
      enabled: true
```

4. Start the application once and review migration logs:
   - scanned
   - migrated
   - skipped
   - unresolvedSpecialties
5. Set the flag back to `false` after the run.

## Verification queries (PostgreSQL)

```sql
SELECT COUNT(*) FROM expert_profiles;
SELECT COUNT(*) FROM expert_specialties;
SELECT user_id FROM expert_profiles ORDER BY user_id;
```

- `expert_profiles` row count should match Mongo `expert_profiles` count.
- `expert_specialties` row count should match Mongo specialty associations count.
- `user_id` list can be used for per-user comparison.

## Unresolved specialties behavior and limitation

Recommended workflow: seed all six starter specialty codes in `expert_specialty_lookup` **before** enabling migration.

If migration logs report unresolved specialty codes:

1. Add missing codes to `expert_specialty_lookup` using a seed changelog update.
2. Re-run migration with the flag enabled.

Limitation: migration is idempotent and skips already-migrated `user_id` rows, so re-running does **not** retroactively update specialties for previously migrated expert profiles, even after missing lookup codes are added later.

## Rollback

If rollback is needed:

1. Truncate `expert_specialties`.
2. Truncate `expert_profiles`.

Order matters due to foreign keys. Mongo data is not changed, so no Mongo data loss occurs.

## Mongo cleanup policy

Do **not** drop Mongo `expert_profiles` in Story 2b. Mongo cleanup is a separate story after Story 9 integration tests pass.
