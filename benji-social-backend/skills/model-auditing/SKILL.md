---
name: model-auditing
description: Rule 5 - every model must be auditable through the project's mechanism (Hibernate Envers revisions plus Spring Data JPA auditing with a base auditable entity, @EnableJpaAuditing and AuditorAware). Use when making entities auditable, adding created/updated by/at fields, or wiring JPA auditing.
---

# Rule 5 - every model is auditable

## Rule

Every model must be auditable. Use the project's existing mechanism:

- **Hibernate Envers** is the mechanism already in place (`hibernate-envers` dependency,
  `audit/BenjiRevisionListener` writing the revision author from `SecurityContextHolder`).
- **Field-level auditing does not exist yet**: there is no `@MappedSuperclass` base entity, no
  `@EnableJpaAuditing`, no `AuditorAware`, and the only `@LastModifiedDate` fields
  (`blog/domain/BlogPostModel`, `blog/domain/BlogCommentModel`) are inert (no `@EntityListeners`).

If a base auditable entity exists -> every model **extends** it (no duplicated fields).
If it does not exist -> create it once in the audit package and make models extend it.

## Base class to create (`audit/AuditableEntity.java`)

```java
@Getter @Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private UUID createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private UUID updatedBy;
}
```

## Wiring

```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class AuditingConfig {

    @Bean
    public AuditorAware<UUID> auditorAware() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
                return Optional.ofNullable(principal.id());
            }
            return Optional.empty();
        };
    }
}
```

`UserPrincipal` = `usermanagement.security.JwtAuthenticationFilter.UserPrincipal` (record, `UUID id()`).

## Traps in this repo

1. **Type mismatch**: reminder/weight/checkin use `OffsetDateTime` with `created_at`/`updated_at`
   columns (`timestamp with time zone`), consultation/blog use `Instant`. The base field type must
   match the existing column type - if they differ, keep the module's existing type (subclass field
   or a module-specific base) and report it rather than changing the DB.
2. **Field shadowing**: an entity that already declares `createdAt`/`updatedAt` must have that field
   **removed** when it starts extending the base, otherwise Hibernate fails with duplicate mapping.
3. **`ddl-auto: validate`**: a table without `created_by`/`updated_by` needs a Liquibase changeset
   (new file wired into `config/liquibase/master.xml`) in the same change.
4. **Envers**: do not remove `@Audited`/`@EntityListeners`/the revision listener; adding Envers
   annotations to a table without an `_aud` table requires changesets. Keep it working.
5. Batch/system writers (schedulers, seed runners, `CarePlanSeedInitializer`, outbox processors) run
   without a principal -> `AuditorAware` returns empty; make sure the new columns are nullable or the
   insert supplies a value.

## Checklist

- [ ] `@MappedSuperclass` auditable base entity exists and is used by every model (or a reported
      exception with the reason)
- [ ] `@EnableJpaAuditing` + `AuditorAware` bean exist
- [ ] no entity keeps a duplicate `createdAt`/`updatedAt` next to the base fields
- [ ] every new column has a Liquibase changeset
- [ ] Envers revision listener untouched and still compiled
- [ ] per-model report: base class vs own timestamps
