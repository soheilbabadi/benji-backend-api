---
name: ownership-checks
description: Rule 7 - every PUT and DELETE must verify that the loaded entity belongs to the owner of the current token before mutating, throwing the project's access-denied exception. Use when adding/auditing update or delete operations, when a service mutates an entity by id, or when reviewing object-level authorization.
---

# Rule 7 - ownership check on every PUT and DELETE

## Rule

For every PUT and DELETE operation, when the entity id exists / is being modified:

1. resolve the current user id from the security context;
2. load the existing entity;
3. compare its owner field (`ownerId`, `userId`, or the owning parent's id) with the caller id;
4. on mismatch throw the project's access-denied exception;
5. apply it in the **service / facade layer where the entity is loaded**, before any mutation,
   inside the same `@Transactional` boundary.

Do **not** skip the check for admin endpoints unless the project explicitly has an admin bypass
convention for that endpoint.

## Where to get the caller id

- Controller: `@AuthenticationPrincipal UserPrincipal principal`
  (`usermanagement.security.JwtAuthenticationFilter.UserPrincipal`, a record with `UUID id()`).
  Controllers already wrap it: private `requireCallerId(principal)` / `requireUserId(principal)`.
  Pass the id down to the service - never read the principal in a repository.
- Alternatively `SecurityContextHolder.getContext().getAuthentication()` as done in
  `consultation/security/ConsultationAuthorizationService#currentPrincipal()`.

## Existing authorization patterns (reuse, do not invent a third one)

| Pattern | Location |
|---|---|
| `petService.requireOwnedPet(petId, callerId)` - shared pet ownership gate | `pet/service/PetService` (used by weight/checkin/reminder) |
| `OwnershipGuard.requireOwner(ownerId, authenticatedUserId)` - static guard | `lostfound/service/ownership/OwnershipGuard` |
| `OwnershipGuard` (`@Component`) - User -> Pet -> Album -> Photo chain | `petmedia/service/OwnershipGuard` |
| `ConsultationAuthorizationService` - `currentPrincipal()`, `callerId()`, `isAdmin()`, `requireAdmin()`, `requireConsultation(id)` | `consultation/security/` |

## Exceptions

- No principal: `throw new BenjiCustomException.ResourceUnauthorizedException("Authentication is required");`
- Not found: the module's existing not-found error, e.g.
  `BenjiCustomException.ResourceNotFoundException` / `BenjiCustomException.ProfileNotFoundException` /
  `MediaErrors` / `PetErrors`.
- Not the owner: `throw new BenjiCustomException.AccessDeniedException("You do not have access to this resource");`
  or the module's established forbidden error (e.g. `ResourceForbiddenException`, petmedia
  `MediaErrors`). Use what the sibling endpoints of that module already use.
- Foreign ids should look like not-found rather than leaking existence where the module already does
  that (see `petmedia/service/OwnershipGuard` doc comment: "Foreign ids always yield NOT_FOUND").

## Template (service layer)

```java
@Transactional
public ReminderResponse update(UUID id, UpdateReminderRequest request, UUID callerId) {
    Reminder reminder = reminders.findById(id)
            .orElseThrow(() -> BenjiCustomException.ResourceNotFoundException.of("Reminder not found"));

    petService.requireOwnedPet(reminder.getPetId(), callerId);   // shared gate
    if (!reminder.getOwnerId().equals(callerId)) {               // direct owner check
        throw new BenjiCustomException.AccessDeniedException("You do not have access to this reminder");
    }
    // ... map DTO -> entity with the MapStruct mapper, then save
}
```

## Admin bypass - only where it already exists

`@PreAuthorize("hasRole('ADMIN')")` on `lookup/controller/LookupController`,
`usermanagement/web/UserRoleAdminController`, `audit/LostFoundAuditAdminController`, and
`requireAdmin()` / `isAdmin()` in `ConsultationAuthorizationService`. Everywhere else: no bypass.
Never add one "to be safe".

## Checklist

- [ ] every `@PutMapping`/`@DeleteMapping` handler passes the caller id into the service
- [ ] the service loads the entity, checks ownership, then mutates
- [ ] owner id never taken from the request body
- [ ] mismatch -> access-denied exception; missing principal -> unauthorized exception
- [ ] admin endpoints only bypass where `@PreAuthorize("hasRole('ADMIN')")`/`requireAdmin()` already is
- [ ] inconsistent siblings fixed and reported (e.g. GET checks, DELETE does not)

## Verification

```bash
grep -rn -E '@(Put|Delete)Mapping' --include=*.java src/main/java
grep -rn -E 'requireOwnedPet|requireOwner|requireConsultation|AccessDeniedException' --include=*.java src/main/java
```
