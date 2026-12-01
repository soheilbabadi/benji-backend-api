# Consultation Liquibase Specification

## Scope

This document specifies PostgreSQL schema objects for the Consultation ExpertProfile feature. It is an implementation input for the project owner to write Liquibase changelogs manually.

No consultation, SharedPetData, attachment, message, answer, or payment PostgreSQL tables are specified here.

## a) PostgreSQL and UUID Strategy

The target PostgreSQL version is PostgreSQL 16, detected from `docker-compose.yml`, where the image is `postgres:16`.

Use `gen_random_uuid()` for UUID default values. PostgreSQL 16 provides this function through PostgreSQL core without requiring the `uuid-ossp` extension.

Do not add `CREATE EXTENSION "uuid-ossp"` for this schema.

## b) `expert_profiles`

Create table `expert_profiles`.

| Column | PostgreSQL type | Nullability | Default |
|---|---|---|---|
| `id` | `uuid` | NOT NULL | `gen_random_uuid()` |
| `user_id` | `uuid` | NOT NULL | none |
| `verification_status` | `expert_verification_status` | NOT NULL | `PENDING` |
| `is_active` | `boolean` | NOT NULL | `false` |
| `bio` | `text` | nullable | none |
| `created_at` | `timestamp with time zone` | NOT NULL | `now()` |
| `updated_at` | `timestamp with time zone` | NOT NULL | `now()` |
| `version` | `bigint` | NOT NULL | `0` |

Create enum type `expert_verification_status` with values:

- `PENDING`
- `VERIFIED`
- `REJECTED`

Constraints:

- Primary key: `expert_profiles(id)`
- Foreign key: `expert_profiles(user_id)` references `tbl_users(id)` ON DELETE RESTRICT. Rationale: Benji uses soft deletion for users; hard deletion of a user must not silently destroy expert profiles or consultation history.
- Unique constraint: `expert_profiles(user_id)`

Indexes:

- `idx_expert_profiles_verification_status` on `verification_status`
- `idx_expert_profiles_is_active` on `is_active`

Prerequisite:

- `tbl_users` must exist before the foreign key is created.
- The repository currently has no Liquibase baseline changelog for `tbl_users`; it is a known prerequisite tracked separately.

## c) `expert_specialty_lookup`

Create table `expert_specialty_lookup` as the controlled specialty vocabulary.

| Column | PostgreSQL type | Nullability | Default |
|---|---|---|---|
| `id` | `uuid` | NOT NULL | `gen_random_uuid()` |
| `code` | `varchar` | NOT NULL | none |
| `label_fa` | `varchar` | NOT NULL | none |
| `label_en` | `varchar` | nullable | none |
| `is_active` | `boolean` | NOT NULL | `true` |
| `created_at` | `timestamp with time zone` | NOT NULL | `now()` |
| `updated_at` | `timestamp with time zone` | NOT NULL | `now()` |

Constraints:

- Primary key: `expert_specialty_lookup(id)`
- Unique constraint: `expert_specialty_lookup(code)`

Indexes:

- `idx_expert_specialty_lookup_is_active` on `is_active`

Lookup integration decision:

- Use a dedicated `expert_specialty_lookup` table.
- Integrating with `tbl_lookups` is possible because `tbl_lookups` already provides a category/code/title/description/active/sort model.
- Trade-off: integrating into `tbl_lookups` reduces schema duplication, but it combines expert specialties with dog-breed and other lookup categories and does not require this feature to add a new table-specific domain.
- Trade-off: a dedicated table keeps specialties under the Consultation bounded context and gives the owner explicit `code`, Persian label and English label columns.
- For this Story 1 specification, proceed with the dedicated table.

## d) `expert_specialties`

Create join table `expert_specialties`.

| Column | PostgreSQL type | Nullability |
|---|---|---|
| `expert_profile_id` | `uuid` | NOT NULL |
| `specialty_lookup_id` | `uuid` | NOT NULL |

Constraints:

- Composite primary key: `(expert_profile_id, specialty_lookup_id)`
- Foreign key: `expert_profile_id` references `expert_profiles(id)` ON DELETE CASCADE
- Foreign key: `specialty_lookup_id` references `expert_specialty_lookup(id)` ON DELETE RESTRICT

Indexes:

- The composite primary key supplies coverage for lookup `(expert_profile_id, specialty_lookup_id)`.
- Create `idx_expert_specialties_specialty_lookup_id` on `specialty_lookup_id` for reverse specialty-to-expert queries.

Do not add `specialties` as a column on `expert_profiles`.

## e) Prerequisites and Ordering

The project owner should write and execute changelogs in this order:

1. Create `expert_specialty_lookup`.
2. Create `expert_profiles` and its `expert_verification_status` enum in the same changelog.
3. Create `expert_specialties`.

The owner must confirm that `tbl_users` exists before the `expert_profiles.user_id` foreign key changelog runs.

Seed data is provided via a SEPARATE Liquibase changelog that the project owner writes AFTER the schema changelogs have run. Initial starter codes (final list is owner-decided):
- NUTRITION
- BEHAVIOR
- DERMATOLOGY
- ORTHOPEDICS
- DENTISTRY
- GENERAL
Persian and English labels are owner-decided and not part of Story 1.

The `expert_verification_status` enum is created and dropped by the SAME changelog that creates and drops `expert_profiles`. No separate enum-only changelog is used. A future module that needs the enum can reuse the existing type.

## f) Rollback Notes

The project owner's rollback implementation should proceed in reverse dependency order:

1. Drop `expert_specialties`.
2. Drop `expert_profiles`.
3. Drop `expert_specialty_lookup`.
4. Drop the `expert_verification_status` enum if that enum was created in the same Consultation changelog scope.

Rollback details:

- Drop join-table foreign keys and table first.
- Drop `expert_profiles` indexes and foreign-key/unique constraints through table rollback before dropping `expert_profiles`.
- Do not drop the PostgreSQL core UUID infrastructure; no `uuid-ossp` extension is required.
- Drop the `expert_verification_status` enum only if the owner confirms no other table or changelog uses it.
