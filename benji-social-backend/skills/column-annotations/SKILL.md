---
name: column-annotations
description: Rule 4 - every field of every JPA model must carry an explicit @Column(name = "..."). Use when adding fields to an entity, auditing an entity for missing @Column names, or before any Liquibase change; includes the ddl-auto validate guardrail.
---

# Rule 4 - explicit `@Column` on every model field

## Rule

Every field of every model has `@Column` with an explicit `name`.
If a field already has `@Column`, verify the name is explicit; add it when missing.
**Never rename an existing explicit column name** unless it violates the project convention - and
then only with a Liquibase changeset.

## Conventions

- Column names are snake_case and must match the Liquibase schema:
  `pet_id`, `owner_id`, `next_due_at`, `is_recurring`, `created_at`, `updated_at`, `public_id`.
- Keep existing attributes when adding the name: `nullable`, `length`, `precision`, `scale`,
  `columnDefinition`, `updatable`, `insertable`.
- Enum fields keep `@Enumerated(EnumType.STRING)` next to `@Column`.
- `@Id` / `@Version`: not required to have a name, but follow the module (some modules name them).
- `@Transient` fields are not columns - leave them alone.
- Embedded/value objects: annotate the fields inside the `@Embeddable`, and the owner field with
  `@Embedded` (+ `@AttributeOverrides` when names must differ).

## Guardrail: `ddl-auto: validate`

`spring.jpa.hibernate.ddl-auto: validate` and Liquibase owns the schema
(`src/main/resources/config/liquibase/master.xml`, `init.xml`). A wrong `@Column(name = ...)`
compiles fine and fails at **startup**. For every name you add:

1. find the real column in the changelogs under `src/main/resources/config/liquibase`
   (`grep -rn "<expected_name>" src/main/resources/config/liquibase`);
2. if it is missing/incorrect, add a Liquibase changeset (`renameColumn` / `addColumn`) with a new
   file wired into `master.xml` - never rely on Hibernate;
3. if a name can only be verified against a running DB, say so in the report.

## Find the gaps

```bash
grep -rn -E '@Column\(\s*(nullable|length|columnDefinition|updatable|insertable|precision|scale)' --include=*.java src/main/java
grep -rn -E '^\s+private .*;' --include=*.java src/main/java/social/benji/benji_backend_api/*/domain | head
```

Baseline: 383 `@Column` annotations exist; reminder/weight/checkin have several without a `name`
(e.g. `reminder/domain/entity/Reminder.java` `@Column(nullable = false)` on `type`, `title`,
`status`).

## Checklist

- [ ] every persistent field has `@Column(name = "...")`
- [ ] names are snake_case and match the Liquibase schema
- [ ] no existing explicit name changed without a changeset
- [ ] `./mvnw -o clean compile` passes and no `@Column` was attached to a `@Transient` field
- [ ] list of added names is reported per model
