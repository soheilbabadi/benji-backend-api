---
name: project-conventions
description: Ground-truth conventions of the benji backend (package layout, layer names, DTO/Lombok/Jackson style, MapStruct setup, error handling, security principal, Liquibase/ddl-auto rules, build commands, missing test suite). Load this first before applying any other rule skill so changes match the existing code instead of inventing a style.
---

# Project conventions (ground truth)

Base package `social.benji.benji_backend_api`. Spring Boot 4.x, Java 25, Maven (`./mvnw`),
PostgreSQL + Liquibase, Hibernate Envers, MongoDB, Redis, MapStruct 1.5.5, Lombok, springdoc-openapi.

## Modules

`audit`, `blog`, `careplan`, `checkin`, `consultation`, `lookup`, `lostfound`, `payment`, `pet`,
`petmedia`, `reminder`, `storage`, `usermanagement`, `weight`, plus infra packages `config`,
`exception`.

## Layer naming (see `package-layout` skill for the law)

- `<module>.controller` (+ `controller/dto`) - HTTP. Legacy `usermanagement/web`, `lostfound/web`.
- `<module>.service` (+ `service/impl`, `service/mapper`, `service/scheduler`) - use cases.
- `<module>.repository` - persistence (Spring Data repositories, JPA entities, seed/migration/event/gateway sub-packages).
- `<module>.domain` (+ `domain/entity`, `domain/model`, `domain/valueobject`) - domain model and value objects.
- Module-level helpers: `consultation/{mapper,security,listener}`, `lostfound/event`,
  `usermanagement/{config,port,port/impl,security,model,dto}`.

## Code style you must copy

- Lombok on models and DTOs: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder`;
  entities also use `@Entity @Table(name = "...")`, explicit `@Id`, `@Version` where optimistic
  locking is used.
- Constructor injection (no `@Autowired` fields). `@RequiredArgsConstructor` is used in controllers
  and some services; others write an explicit constructor.
- Jackson: `@JsonProperty(access = JsonProperty.Access.READ_ONLY)` for server-owned fields
  (`id`, `ownerId`, `status`, `publicId`, timestamps, `version`), `@JsonIgnore` for internal ids.
- Swagger/OpenAPI: `io.swagger.v3.oas.annotations.*` (`@Tag`, `@Operation`, `@Parameter` in
  controllers). `@Schema` (`io.swagger.v3.oas.annotations.media.Schema`) is the annotation for DTOs.
- MapStruct: already configured in `pom.xml` (`mapstruct`, `mapstruct-processor`,
  `lombok-mapstruct-binding` in `annotationProcessorPaths`). Existing mappers:
  `consultation/mapper/*Mapper.java` with `@Mapper(componentModel = "spring", uses = ...)`,
  `toDto(entity)` and `@BeanMapping(ignoreByDefault = true)` + `@Mapping` `toModel(dto)`.
- Column naming: snake_case, matching Liquibase (`pet_id`, `owner_id`, `next_due_at`,
  `is_recurring`, `created_at`, `updated_at`).
- Timestamps: `OffsetDateTime` in reminder/weight/checkin, `Instant` in consultation/blog.

## Errors and authorization

- Central errors: `exception/BenjiCustomException` with nested `ResourceNotFoundException`,
  `ResourceUnauthorizedException`, `AccessDeniedException`, `ResourceForbiddenException`,
  `DuplicateEntityException`, `ValidationException`, `ApplicationServerException`, ...
  (user-management/auth codes such as `OtpInvalidException`, `OtpRateLimitedException`,
  `UserBlockedException`, `ProfileNotFoundException`, ... are nested there too)
  plus `exception/BenjiExceptionHandler` (`@RestControllerAdvice`; handles
  `ConstraintViolationException`).
- Module error factories: `petmedia/service/exception/MediaErrors`,
  `pet/domain/exception/PetErrors`.
- Principal: `usermanagement.security.JwtAuthenticationFilter.UserPrincipal` (record, `UUID id()`),
  injected as `@AuthenticationPrincipal UserPrincipal principal`; controllers use a private
  `requireCallerId(principal)` / `requireUserId(principal)` helper. Server-side caller id also comes
  from `SecurityContextHolder` (see `audit/BenjiRevisionListener`,
  `consultation/security/ConsultationAuthorizationService`).
- Ownership gates: `pet/service/PetService#requireOwnedPet(petId, ownerId)` (shared pet gate),
  `lostfound/service/ownership/OwnershipGuard#requireOwner(...)`,
  `petmedia/service/OwnershipGuard` (`@Component`), `ConsultationAuthorizationService`
  (`currentPrincipal()`, `callerId()`, `isAdmin()`, `requireAdmin()`, `requireConsultation(id)`).
- Admin: `@PreAuthorize("hasRole('ADMIN')")` only on `lookup/controller/LookupController`,
  `usermanagement/web/UserRoleAdminController`, `audit/LostFoundAuditAdminController` (+
  `requireAdmin()` in `ConsultationAuthorizationService`). No global admin bypass.
- Routes: `/api/**`; `config/SecurityConfig.java` is stateless JWT.

## Database rules

- `spring.jpa.hibernate.ddl-auto: validate` - **Liquibase owns the schema**
  (`src/main/resources/config/liquibase/master.xml`, `init.xml`). A wrong column name or a new field
  without a changeset fails at startup, not at compile time.
- Never rely on Hibernate to create/alter columns; add a changeset instead.
- Hibernate Envers is enabled (`hibernate-envers` + `audit/BenjiRevisionListener`).

## Build / verification

```bash
./mvnw -o clean compile     # the gate used for every refactor; must be BUILD SUCCESS
./mvnw -o test              # currently "No tests to run"
```

- `src/test` has **no test sources** (Testcontainers deps are declared but unused). Report the empty
  suite honestly; if you add tests, use Testcontainers + JUnit 5 as declared in `pom.xml`.
- `target/classes` must be rebuilt with `clean` after package moves, otherwise stale classes from
  the old package are still component-scanned.

## Documentation

`docs/*.md` holds per-story design notes (careplan, checkin, consultation, reminder, weight,
lost-found, database requirements). When a decision is not covered here, check `docs/` before
inventing a convention.
