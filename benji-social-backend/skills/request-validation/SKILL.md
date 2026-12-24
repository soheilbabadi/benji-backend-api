---
name: request-validation
description: Rule 6 - every POST, PUT and DELETE endpoint must trigger Jakarta Bean Validation. Use when adding or auditing write endpoints: @Valid on @RequestBody, @NotNull/@NotBlank/@Size with readable messages on request DTOs, validated path variables on DELETE, and matching @Schema(requiredMode) documentation.
---

# Rule 6 - validation on every POST / PUT / DELETE

## Rule

Every POST, PUT and DELETE endpoint must be validated:

- constraints on the request DTO fields (`@NotNull`, `@NotBlank`, `@Size`, `@Pattern`, `@Positive`,
  `@Email`, `@Past`, `@Future`, ...) each with a readable `message`;
- `@Valid` on `@RequestBody` (POST/PUT) and on any other request-bound parameter carrying
  constraints (path variable, `@ModelAttribute`, nested body);
- DELETE: validate path variables (`@Validated` on the controller + `@PathVariable @NotNull(...)`)
  or the request body (`@Valid @RequestBody`) where applicable.

## Existing pattern (already used in ~55 places)

```java
@RestController
@Validated                                     // needed for constraints on @PathVariable
@RequiredArgsConstructor
public class ReminderController {

    @PostMapping
    public ResponseEntity<ReminderResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateReminderRequest request) { ... }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable @NotNull(message = "Reminder id is required") UUID id) { ... }
}
```

DTO side:

```java
@Schema(description = "Create a reminder")
public record CreateReminderRequest( // or Lombok class - follow the module
        @Schema(description = "Reminder title", example = "Heartworm medicine", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Reminder title is required")
        @Size(max = 200, message = "Reminder title must be at most 200 characters")
        String title,
        ...) {}
```

## Rules

1. Follow the module's existing style: most modules use Lombok classes with
   `@Getter/@Setter/@NoArgsConstructor/@AllArgsConstructor/@Builder`; `payment`/`consultation` use
   records in places. Do not convert a class to a record (or back) as part of this.
2. Constraints belong on the **request** DTOs (`CreateXxxRequest`, `UpdateXxxRequest`), not on
   response DTOs - unless the same class is used as input.
3. Add `@Valid` to nested objects and collections (`@Valid @NotEmpty List<XxxRequest> items`).
4. Do not annotate `@AuthenticationPrincipal`, `@RequestParam Pageable`/`Page`, or framework
   parameters with constraints.
5. `message` attributes must be human readable and state the field:
   `@NotBlank(message = "Reminder title is required")`, `@Positive(message = "Interval value must be greater than zero")`.
6. Mirror the constraint in OpenAPI: `@Schema(requiredMode = Schema.RequiredMode.REQUIRED,
   maxLength = 200, description = "...")` so Swagger matches the validation.
7. Errors must flow through `exception/BenjiExceptionHandler` (`@RestControllerAdvice`). It already
   handles `ConstraintViolationException`; if `MethodArgumentNotValidException` is not handled there
   yet, **add a handler method to that class** (do not create a second advice) and report it.
8. Validate on the controller boundary only - services keep their own invariant checks.

## Checklist

- [ ] every `@PostMapping`/`@PutMapping`/`@PatchMapping` has `@Valid @RequestBody` (or an explicit
      report that the endpoint takes no body)
- [ ] every `@DeleteMapping` has validated path variables or a validated body; controller is
      `@Validated`
- [ ] every request DTO field that is mandatory has a constraint with a readable `message`
- [ ] Swagger `@Schema` mirrors the constraints (`requiredMode`, `maxLength`)
- [ ] `BenjiExceptionHandler` maps validation failures to 400 with the project's `ErrorResponse`

## Verification

```bash
grep -rn -E '@(Post|Put|Patch|Delete)Mapping' --include=*.java src/main/java | wc -l
grep -rn '@Valid' --include=*.java src/main/java | wc -l          # baseline 55 -> must cover every write endpoint
grep -rn 'jakarta.validation' --include=*.java src/main/java | wc -l
./mvnw -o clean compile
```
