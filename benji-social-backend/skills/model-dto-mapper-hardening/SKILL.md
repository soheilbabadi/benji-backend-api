---
name: model-dto-mapper-hardening
description: Systematically refactor this Spring Boot/JPA codebase so every @Entity model has a @Schema-annotated DTO, a MapStruct mapper, explicit @Column names, auditing, Bean Validation on every POST/PUT/DELETE endpoint, and an ownership check on every PUT/DELETE. Use when asked to "add DTOs and mappers", "replace manual mapping", "add @Schema/@Column everywhere", "make all models auditable", "put validation on write endpoints", or "enforce ownership on update/delete".
---

# Model -> DTO -> Mapper hardening (whole-codebase refactor)

Applies to this repository: `social.benji.benji_backend_api`
(Spring Boot 4.x, Java 25, JPA/Hibernate + Liquibase, Hibernate Envers, MapStruct 1.5.5, Lombok, springdoc-openapi, PostgreSQL + MongoDB + Redis).

**Golden rule:** follow the conventions that already exist in the code. Do not invent a new style.
When one of the rules below conflicts with what the code already does, follow the code and
**report the conflict** (rule number, file, what you chose, why).

---

## Companion skills - the rules live in their own skill files

This skill is the **ordered workflow**. Each rule has its own durable skill (see `skills/README.md`);
load the one for the step you are on and follow it:

| Step | Rule skill |
|---|---|
| 0 | `project-conventions` - ground truth: layer names, DTO/MapStruct/Jackson style, errors, principal, build commands, Liquibase rules |
| - | `package-layout` - layer naming law (`api`->`controller`, `application`->`service`, `infrastructure`/`persistence`->`repository`) |
| 2 | `column-annotations` (Rule 4) and `model-auditing` (Rule 5) |
| 3 | `dto-schema` (Rule 1) |
| 4 | `mapstruct-mappers` (Rule 2) |
| 5 | `no-manual-mapping` (Rule 3) |
| 6 | `request-validation` (Rule 6) |
| 7 | `ownership-checks` (Rule 7) |

The summary below is the index of those rules; the rule skills are authoritative for detail and
contain the templates, checklists and verification greps.

---

## Hard rules (acceptance criteria)

The refactor is complete only when **all** of these hold:

1. **DTO per model** - every JPA entity/model has a DTO with **exactly the same fields**; every DTO
   field carries `@Schema(description = ...)` and, where useful, `example = ...`. Reuse the existing
   DTO package + naming convention. If a DTO already exists for the model, audit it and add the
   missing `@Schema` annotations - never create a duplicate.
2. **MapStruct mapper per model** - every model has a `@Mapper(componentModel = "spring")` interface
   with entity->DTO and DTO->entity methods, in the project's mapper package/naming. If a mapper
   already exists, complete it instead of creating a new one.
3. **No manual mappings** - no `BeanUtils.copyProperties`, no hand-written `setX(getX())` chains, no
   `new XxxDto(...)` conversion code, no hand-written `toDto`/`toEntity` helpers. Replace each with a
   call to the MapStruct mapper, then delete the now-unused manual method and its imports.
   Never touch `target/generated-sources` (MapStruct output).
4. **`@Column` on every model field** - explicit `name = "..."` on every field. Verify existing
   `@Column`s have an explicit name; add the name when missing. Never rename an existing explicit
   column name unless it violates the project convention - and never silently, because
   `ddl-auto: validate` + Liquibase owns the schema (see Traps).
5. **Every model auditable** - use the project's existing auditing mechanism. If the project has a
   base auditable entity, every model **extends** it instead of duplicating fields. Ensure
   `@EnableJpaAuditing` is configured and an `AuditorAware` implementation exists; add them if missing.
6. **Validation on every POST/PUT/DELETE** - Jakarta Bean Validation constraints (`@NotNull`,
   `@NotBlank`, `@Size`, `@Email`, `@Positive`, ...) with readable `message` attributes on the
   request DTO fields; `@Valid` on `@RequestBody` (POST/PUT) and on any other request-bound
   parameter carrying constraints (path variables, `@ModelAttribute`). DELETE: validate path
   variables (`@PathVariable @NotNull` + `@Validated` on the controller) or the request body where
   applicable.
7. **Ownership check on every PUT/DELETE** - when the entity id exists / is being modified, load the
   existing entity and compare its owner field with the current token's user id; throw the project's
   access-denied exception on mismatch. Get the user id from the security context
   (`@AuthenticationPrincipal` / `SecurityContextHolder`), and place the check in the service /
   facade layer where the entity is loaded, following the project's existing authorization pattern.
   Do **not** skip the check for admin endpoints unless the project explicitly has an admin bypass
   convention.
8. **Build + tests green** - `./mvnw -o clean compile` passes and the test suite passes.

---

## Execution order (do not reorder)

1. Read and map the existing structure (packages, base entities, security config, existing DTOs,
   mappers, validation patterns, exception handlers, ownership guards).
2. Audit models for `@Column` and auditing.
3. Create / complete DTOs with `@Schema`.
4. Create / complete MapStruct mappers.
5. Replace manual mappings.
6. Add validation to write endpoints.
7. Add ownership checks to PUT/DELETE.
8. Compile and run the tests.

Report the structure map and every ambiguity **before** starting to edit, then work through the
steps in order. Small, verifiable batches: move/rename with `git mv`, rewrite imports across the
whole tree, then compile.

## Step 1 - Map the structure first

Collect and write down (a short note in the chat or a scratch file):

- module packages and their layers: `<module>.{controller,dto,service,repository,domain,...}`
- every `@Entity` / `@Document` / JPA model and its table name
- existing base classes (`@MappedSuperclass`), auditing annotations, `@EnableJpaAuditing`
- `SecurityConfig`, the principal type, and how controllers read the caller id
- exception handling (`@RestControllerAdvice`) and the access-denied exception type
- existing DTO naming (`XxxDto` vs `XxxRequest`/`XxxResponse`) per module
- existing MapStruct mappers and their method names
- existing ownership guards / `requireOwner`-style helpers
- Liquibase changelog layout and `spring.jpa.hibernate.ddl-auto`

Useful discovery commands:

```bash
grep -rn '@Entity'                 --include=*.java src/main/java | sort
grep -rn -E '@MappedSuperclass|@EntityListeners|@EnableJpaAuditing|AuditorAware' --include=*.java src/main/java
grep -rn -E '@Column'              --include=*.java src/main/java | wc -l
grep -rn -E '@Schema'              --include=*.java src/main/java | wc -l
grep -rln 'org.mapstruct'          --include=*.java src/main/java
grep -rn -E '@AuthenticationPrincipal|SecurityContextHolder' --include=*.java src/main/java
grep -rn -E 'AccessDeniedException|Forbidden'                --include=*.java src/main/java
grep -rn -i -A5 'jpa:'            src/main/resources/application*.yml
```

## Step 2 - `@Column` on every model field + auditing

### 2a. `@Column`

For every field of every entity (including embedded/value objects and `@ElementCollection`s):

- add `@Column(name = "<snake_case_name>", ...)` keeping existing `nullable`, `length`,
  `precision`, `scale`, `columnDefinition`, `updatable`, `insertable`;
- the naming convention in this repo is snake_case matching the column created by Liquibase
  (`pet_id`, `owner_id`, `next_due_at`, `is_recurring`, `created_at`, `updated_at`);
- `@Id`, `@Version` and `@Transient` fields are excluded from the "must have a name" rule, but
  give `@Id` a `@Column(name = ...)` when the rest of the module does;
- enum fields keep `@Enumerated(EnumType.STRING)` together with `@Column`.

**Trap:** `spring.jpa.hibernate.ddl-auto=validate` - the schema is owned by Liquibase. Adding a
`name` that differs from the real column breaks application startup. Verify each new name against
the changelogs under `src/main/resources/config/liquibase` (and `db/changelog` if present) before
renaming anything. If a column name is genuinely wrong, add a Liquibase changeset
(`renameColumn`) in the same commit - never rely on `ddl-auto`.

### 2b. Auditing

The audit mechanism in this repo is **Hibernate Envers** (`hibernate-envers`, revision history via
`audit/BenjiRevisionListener`, which reads `SecurityContextHolder` -> `UserPrincipal`). Field-level
Spring Data auditing is only half-wired: `blog/domain/BlogPostModel` and
`blog/domain/BlogCommentModel` use `@LastModifiedDate` **without** `@EntityListeners`, and there is
no `@EnableJpaAuditing`, no `AuditorAware`, no `@MappedSuperclass` base entity.

Therefore:

1. If a base auditable entity exists (check first) -> every model `extends` it, deleting the
   duplicated `createdAt/updatedAt/createdBy/updatedBy` fields.
2. If it does not exist -> create one in the audit package, e.g.
   `social.benji.benji_backend_api.audit.AuditableEntity`:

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

3. Enable it: `@EnableJpaAuditing(auditorAwareRef = "auditorAware")` on the `@Configuration` /
   the application class, plus an `AuditorAware<UUID>` bean that reads the principal:

```java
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
```

4. Do **not** break existing columns: many models already declare `createdAt`/`updatedAt` with
   `OffsetDateTime` and columns `created_at` / `updated_at`. When moving them to the base class,
   the base field type and column name must match the existing DB column, and the subclass field
   must be removed (a subclass field shadows the base field). If a model has no
   `created_at`/`updated_at` in the DB, add a Liquibase changeset - do not let Hibernate create it.
5. Keep Envers working: do not remove `@Audited` / `@EntityListeners` / the revision listener, and
   make sure the new base-class columns are nullable or defaulted so existing inserts still work.

Report which models end up extending the base and which keep bespoke timestamps, and any Liquibase
changeset you had to add.

## Step 3 - DTOs with `@Schema`

Conventions found in this repo (copy them):

- Lombok: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`
- Jackson on server-owned fields: `@JsonProperty(access = JsonProperty.Access.READ_ONLY)` for ids,
  status, timestamps, version; `@JsonIgnore` for internal ids that must never be serialized
- DTO package per module: `<module>.controller.dto` (checkin, reminder, weight, careplan, pet) or
  `<module>.dto` (consultation, lookup, petmedia, blog, lostfound via `web/dto`)
- Naming: aggregate DTO = `XxxDto`; write payloads = `CreateXxxRequest` / `UpdateXxxRequest`;
  read payloads = `XxxResponse`. **Reuse the names that already exist** - do not rename existing
  DTO classes, and do not create `XxxDto` when the module already uses `XxxResponse`/`XxxRequest`.
- `@Schema` comes from `io.swagger.v3.oas.annotations.media.Schema` (springdoc-openapi is on the
  classpath; today the repo uses `io.swagger.v3.oas.annotations.{Tag,Operation,Parameter}` in
  controllers but has **zero** `@Schema` annotations on DTOs).

Template:

```java
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Schema(name = "ReminderDto", description = "Reminder of a pet care task")
public class ReminderDto {

    @Schema(description = "Reminder identifier", example = "6f1d2c4a-8f39-4c47-9d5e-0f1a2b3c4d5e")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID id;

    @Schema(description = "Pet the reminder belongs to", example = "0b7c9d1e-2f34-4a56-8b90-1c2d3e4f5a6b")
    private UUID petId;

    @Schema(description = "Reminder title", example = "Heartworm medicine", maxLength = 200)
    private String title;

    @Schema(description = "When the reminder is next due", example = "2026-12-24T09:30:00+03:30")
    private OffsetDateTime nextDueAt;
}
```

Rules:

- the DTO must expose **exactly** the entity's fields (same names, same types); write-only/service
  internals stay out of the DTO only if the entity does not have them either;
- every field gets `@Schema` with a `description`; add `example`, `requiredMode`, `maxLength`,
  `nullable`, `allowableValues` when they carry information;
- if a DTO already exists, audit it field-by-field against the entity and add the missing `@Schema`
  annotations - do not create a second DTO;
- if a field is intentionally hidden from the API, keep the existing `@JsonIgnore` and document why
  in the `@Schema(description = ...)` (or `hidden = true`).

## Step 4 - MapStruct mappers

Existing example to copy (`consultation/mapper/ConsultationMapper.java`):

```java
@Mapper(componentModel = "spring", uses = ConsultationAnswerMapper.class)
public interface ConsultationMapper {

    ConsultationDto toDto(Consultation consultation);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "petId", source = "petId")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "subject", source = "subject")
    Consultation toModel(ConsultationDto consultationDto);
}
```

Conventions:

- file in `<module>.mapper` (or `<module>.service.mapper` / `<module>.controller.mapper` if that is
  what the module already uses); interface name `XxxMapper`;
- `@Mapper(componentModel = "spring")`; add `uses = {...}` when a DTO embeds another DTO/mapper;
- entity -> DTO: `XxxDto toDto(Xxx entity)` (plus `List<XxxDto> toDto(List<Xxx> entities)` when the
  code needs collections);
- DTO -> entity: `Xxx toModel(XxxDto dto)` - this repo's existing mappers use `toModel`; if the
  module already uses `toEntity`, keep `toEntity`. **Report** the naming you chose per module;
- DTO -> entity methods must be `@BeanMapping(ignoreByDefault = true)` with explicit `@Mapping`s so
  server-managed fields (`id`, `ownerId`, `status`, `createdAt`, `version`, ...) can never be
  overwritten from a client payload;
- keep mappers stateless; never put business logic in them (use `@Mapping(expression = ...)` only
  when unavoidable, `qualifiedByName` helpers otherwise);
- MapStruct is wired for Lombok via `lombok-mapstruct-binding` in `annotationProcessorPaths`, so
  Lombok builders/getters and MapStruct work together out of the box - do not add `@Mapper(uses =
  ...)` for Lombok or change the `maven-compiler-plugin` configuration;
- do not create a mapper for a DTO that is a pure request payload with no entity counterpart; if a
  model only ever travels as `Create/Update` requests, still provide the `XxxDto` + `XxxMapper` pair
  and let the controllers use them, or explicitly report the exception.

## Step 5 - Replace manual mappings

Search for and eliminate:

```bash
grep -rn 'BeanUtils.copyProperties'                                    --include=*.java src/main/java
grep -rn -E 'new [A-Z][A-Za-z]*(Dto|Response|Request)\('              --include=*.java src/main/java
grep -rn -E '\.set[A-Z][A-Za-z]*\(\s*[a-zA-Z]+\.[gG]et'               --include=*.java src/main/java
grep -rn -E '(private|public|static).*\b(toDto|toEntity|toModel|mapTo|fromEntity|asDto)\(' --include=*.java src/main/java
```

For each hit:

1. replace the body with the injected MapStruct mapper call (`XxxMapper` is a Spring bean ->
   constructor/`@RequiredArgsConstructor` injection; modules here use plain constructor injection
   rather than `@Autowired` fields);
2. when the manual method is a private helper used only for conversion, delete it and its imports
   once every call site is migrated;
3. when a "manual mapping" is actually a *mapper class* (e.g. `consultation/mapper/*Mapper.java`
   already MapStruct, or `lostfound/web/LostFoundMapper.java`, `LostFoundDtos.java`), prefer
   converting that class into the MapStruct interface rather than leaving two mechanisms;
4. keep behaviour identical: `@JsonProperty(access = READ_ONLY)` / `@JsonIgnore` semantics, null
   handling, and derived fields must produce the same JSON as before;
5. `git diff` must show no changes under `target/generated-sources`.

## Step 6 - Validation on every POST / PUT / DELETE

Existing pattern to follow (already used in ~55 places): `jakarta.validation` constraints on
request DTOs, `@Valid` on `@RequestBody`, and `BenjiExceptionHandler` which already handles
`ConstraintViolationException`.

```java
@PostMapping
public ResponseEntity<ReminderResponse> create(@AuthenticationPrincipal UserPrincipal principal,
                                               @Valid @RequestBody CreateReminderRequest request) { ... }

@DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal principal,
                                   @PathVariable @NotNull(message = "Reminder id is required") UUID id) { ... }
```

Rules:

- POST/PUT: `@Valid @RequestBody` on every request DTO; add `@NotNull`/`@NotBlank`/`@Size`/`@Pattern`
  /`@Positive`/`@Email`/`@Past`/`@Future` per field, each with a readable `message`, e.g.
  `@NotBlank(message = "Reminder title is required")`;
- nested objects / collections of DTOs get `@Valid` as well (`@Valid @NotEmpty List<XxxRequest> items`);
- DELETE with path variables: annotate the controller with `@Validated` and the path variable with
  the constraint (e.g. `@PathVariable @NotNull(message = "...") UUID id`), or validate the body
  with `@Valid @RequestBody` when the endpoint takes one;
- do **not** add constraints to `@AuthenticationPrincipal` / `Pageable` parameters;
- keep validation out of the DTOs used purely as responses (`XxxResponse`/`XxxDto`) unless the same
  class is also used as input;
- verify the resulting 400 payload still goes through `BenjiExceptionHandler`; if
  `MethodArgumentNotValidException` is not handled there yet, add a handler (do not create a new
  advice class) and report it;
- mirror the constraint in `@Schema(requiredMode = REQUIRED)` so Swagger matches the validation.

## Step 7 - Ownership check on every PUT / DELETE

The project's existing authorization patterns (use the one that matches the module, do not invent a
third one):

| Pattern | Where | Notes |
|---|---|---|
| `petService.requireOwnedPet(petId, callerId)` | `pet/service/PetService` - used by weight/checkin/reminder-style modules | shared pet ownership gate |
| `OwnershipGuard.requireOwner(ownerId, authenticatedUserId)` | `lostfound/service/ownership/OwnershipGuard` | static guard |
| `OwnershipGuard` (`@Component`) | `petmedia/service/OwnershipGuard` | User -> Pet -> Album -> Photo chain |
| `ConsultationAuthorizationService` (`currentPrincipal()`, `callerId()`, `requireAdmin()`, `requireConsultation(id)`) | `consultation/security/` | reads `SecurityContextHolder`, exposes `isAdmin()` |

Controller side: the caller id comes from `@AuthenticationPrincipal UserPrincipal principal`
(`usermanagement/security/JwtAuthenticationFilter.UserPrincipal`, a record with `UUID id()`), and
controllers already wrap it in a `requireCallerId(principal)` / `requireUserId(principal)` helper.
Service side: pass the caller id down; the service loads the entity and compares ownership.

Rules for every PUT and DELETE:

1. resolve the current user id from the security context (`@AuthenticationPrincipal` where the
   controller already has it, otherwise `SecurityContextHolder` as `ConsultationAuthorizationService`
   does); if there is no authenticated principal throw
   `BenjiCustomException.ResourceUnauthorizedException("Authentication is required")`;
2. load the existing entity first (it must exist - if not, the module's existing not-found
   exception, e.g. `BenjiCustomException.ResourceNotFoundException`);
3. compare the entity's owner field (`ownerId`, `userId`, or the owning parent's id) with the caller
   id; on mismatch throw `BenjiCustomException.AccessDeniedException` (or the module's own
   `...ForbiddenException` when that is the established one, e.g. petmedia `MediaErrors`);
4. do the check **before** mutating, and do it inside the same `@Transactional` boundary as the
   write;
5. never trust an owner id coming from the request body - the body may not set the owner;
6. parity with the rest of the code: PUT and DELETE must behave like the corresponding GET/create -
   if you find an existing inconsistency (e.g. GET checks, DELETE does not), fix it and report it.

Admin handling: an admin bypass exists only where the code already declares it (`@PreAuthorize
("hasRole('ADMIN')")` on `lookup/controller/LookupController`, `usermanagement/web/
UserRoleAdminController`, `audit/LostFoundAuditAdminController`, and `requireAdmin()` /
`isAdmin()` in `ConsultationAuthorizationService`). For any other endpoint, do **not** add a bypass.

---

## Repository facts (snapshot: 2026-12-24) - re-verify before acting

Baseline numbers, useful as a before/after check:

- ~46 files declare `@Id` (JPA entities / Mongo documents), 383 `@Column` annotations, most without
  an explicit `name` in the reminder/weight/checkin modules
- **0** `@Schema` annotations anywhere in `src/main/java`
- MapStruct 1.5.5.Final (`mapstruct` + `mapstruct-processor` + `lombok-mapstruct-binding` 0.2.0 in
  `annotationProcessorPaths`); only `consultation/mapper/*Mapper.java` uses it today
- `@MappedSuperclass`: none. `@EntityListeners`: none. `@EnableJpaAuditing`: none. `AuditorAware`:
  none. `@LastModifiedDate`: only `blog/domain/BlogPostModel` + `BlogCommentModel` (inert)
- Hibernate Envers is enabled (`hibernate-envers` + `audit/BenjiRevisionListener`)
- `spring.jpa.hibernate.ddl-auto: validate`, Liquibase owns the schema
  (`src/main/resources/config/liquibase/master.xml`, `init.xml`)
- security: `config/SecurityConfig.java` (stateless JWT), principal =
  `usermanagement.security.JwtAuthenticationFilter.UserPrincipal` (record, `UUID id()`)
- exceptions: `exception/BenjiCustomException` (nested `ResourceNotFoundException`,
  `ResourceUnauthorizedException`, `AccessDeniedException`, `ResourceForbiddenException`,
  `DuplicateEntityException`, `ValidationException`, ...; user-management/auth codes such as
  `OtpInvalidException`, `OtpRateLimitedException`, `UserBlockedException` are nested there too)
  + `exception/BenjiExceptionHandler` (`@RestControllerAdvice`, handles `ConstraintViolationException`)
- per-module error factories also exist: `petmedia/service/exception/MediaErrors`,
  `pet/domain/exception/PetErrors`
- **`src/test` contains no test sources** (Testcontainers deps are declared but unused). "Run the
  tests" therefore means `./mvnw -o test` reporting `No tests to run`; do not claim tests passed -
  report that the suite is empty, and if you add tests, use Testcontainers as declared.

## Traps specific to this repository

1. `ddl-auto: validate` - a wrong `@Column(name = ...)` fails at startup, not at compile time.
   Cross-check every name against the Liquibase changelogs; add changesets for anything new.
2. Adding audit columns (`created_by`, `updated_by`, `created_at`, `updated_at`) to a table that
   lacks them requires a Liquibase changeset AND matching the existing column types
   (`timestamp with time zone` / `OffsetDateTime` in reminder/weight/checkin vs `Instant` in
   consultation).
3. `@MappedSuperclass` + `extends` on an entity that already declares the same field name causes
   Hibernate mapping errors - remove the duplicated field when you move it to the base class.
4. Envers + auditing: adding `@Audited` or changing entity listeners can break existing revision
   tables; keep the current annotations and only add.
5. Two `PaymentGateway` types already exist (`payment/service/PaymentGateway` and
   `payment/domain/PaymentGateway`) - a careless wildcard import creates ambiguity. Use explicit
   imports when adding mappers/DTOs in the payment module.
6. `lostfound` uses String ids and a `lostfound/web` (+ `lostfound/web/dto`) package, while
   `usermanagement` also has a `web` package - these are controller packages under a different name;
   do not rename them as part of this refactor (report if the rule should apply).
7. Several modules keep the same class name in different layers (e.g. `payment/domain/PaymentStatus`
   vs `payment/domain/valueobject/PaymentStatus`) - always use FQN-qualified imports in new files.
8. `@BeanMapping(ignoreByDefault = true)` is mandatory on DTO->entity methods: the codebase relies on
   never letting a client payload set `id`, `ownerId`, `status`, `publicId`, `version`.

## Verification commands (run before declaring done)

```bash
./mvnw -o clean compile                                   # must be BUILD SUCCESS
./mvnw -o test                                            # currently no tests
find target/classes -type d \( -name api -o -name application -o -name infrastructure -o -name persistence \)
grep -rn '@Schema' --include=*.java src/main/java | wc -l  # > 0, one per DTO field
grep -rn 'BeanUtils.copyProperties' --include=*.java src/main/java          # must be empty
grep -rn -E 'new [A-Z][A-Za-z]*(Dto|Response)\(' --include=*.java src/main/java  # must be empty
grep -rln '@Entity' --include=*.java src/main/java | wc -l                 # models with a DTO+mapper
grep -rln 'org.mapstruct.Mapper' --include=*.java src/main/java | wc -l     # == number of models
git diff --stat -- target/generated-sources                                 # must be empty
```

## Reporting (required at the end of the run)

Produce a table with one row per model: `model | DTO | mapper | @Column names added | auditing
(base class or own fields) | endpoints validated | ownership checks`. Then list every ambiguity you
hit and how you resolved it, for example:

- models that already had a DTO under a different name (kept, extended with `@Schema`);
- modules whose DTOs are `Request`/`Response` pairs instead of a single `XxxDto`;
- `toModel` vs `toEntity` naming;
- entities with no owner field (lookup/admin tables) - no ownership check possible;
- endpoints that are already `@PreAuthorize("hasRole('ADMIN')")`;
- any Liquibase changeset added and why;
- the fact that the test suite is empty.




