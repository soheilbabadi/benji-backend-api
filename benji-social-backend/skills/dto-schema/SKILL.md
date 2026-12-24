---
name: dto-schema
description: Rule 1 - every JPA model must have a DTO with exactly the same fields and @Schema(description + example) on every field. Use when creating a DTO, auditing an existing DTO, or asked to document/annotate API payloads with OpenAPI @Schema.
---

# Rule 1 - one DTO per model, every field annotated with `@Schema`

## Rule

For every JPA entity/model there must be a DTO with **exactly the same fields** (same names, same
types). Every DTO field carries `@Schema` with a `description`, and `example` where useful.

- Reuse the module's existing DTO package + naming convention.
- If a DTO already exists for the model: **audit it and add the missing `@Schema`** - never create a
  duplicate class.
- Do not rename existing DTO classes.

## Conventions (copy them, do not invent)

- Annotations: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` (Lombok).
- Jackson on server-owned fields: `@JsonProperty(access = JsonProperty.Access.READ_ONLY)` for
  `id`, `ownerId`, `status`, `publicId`, timestamps, `version`; `@JsonIgnore` for internal ids.
- `@Schema` = `io.swagger.v3.oas.annotations.media.Schema` (springdoc is on the classpath).
- Package: `<module>.controller.dto` or `<module>.dto` or `<module>.web.dto` - whatever the module
  already uses (`checkin/controller/dto`, `consultation/dto`, `usermanagement/web/dto`, ...).
- Naming: aggregate DTO = `XxxDto`; write payloads = `CreateXxxRequest` / `UpdateXxxRequest`;
  read payloads = `XxxResponse`. Keep the names that exist.

## Template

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

Field-level `@Schema` attributes worth using: `description` (always), `example`, `requiredMode`,
`maxLength`, `nullable`, `allowableValues`, `hidden`.

## Checklist

- [ ] field list of DTO == field list of entity (compare line by line, including inherited audit fields)
- [ ] every field has `@Schema(description = ...)`
- [ ] examples are realistic and valid for the type (`UUID`, ISO-8601 with offset, enum names)
- [ ] enum fields: `allowableValues` or a description listing the values
- [ ] no second DTO class for the same model
- [ ] `@JsonIgnore` / `READ_ONLY` semantics unchanged from the pre-existing DTO

## Verification

```bash
grep -rn '@Schema' --include=*.java src/main/java | wc -l     # currently 0 -> must grow, one per field
```

Baseline: the repo currently has **zero** `@Schema` annotations and DTOs exist per module
(`consultation/dto/ConsultationDto`, `checkin/controller/dto/*Response`, `payment/service/dto/*`).
Report any model that has no DTO at all and no obvious naming to follow.
