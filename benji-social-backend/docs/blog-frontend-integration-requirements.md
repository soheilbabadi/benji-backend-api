# Benji Blog — Backend Integration Requirements and Access-Control Model

Status: **Implemented.** Reflects the access-control model, JWT role handling and
rate-limit behavior actually present in the code.
Revised: 2026-12-28 after implementation and a JWT role-parsing security audit.
Supersedes earlier drafts that assumed ordinary authenticated users, a per-author
ownership model, a `BLOG_ADMIN`-specific role, IP-keyed rate limiting, or a
`blogAdmin` response flag.

Sections are tagged so implemented behavior is not confused with aspirations:

- **[Implemented]** — present in the code today.
- **[Limitation]** — a known, accepted constraint of the current design.
- **[Future]** — not part of the current implementation.

## 1. User and access-control model

The blog has exactly **two** visitor types. There is no third category.

### 1.1 Administrator

The blog administrator is identified by the **existing platform role**:

```java
social.benji.benji_backend_api.usermanagement.domain.UserRole.ADMIN
```

Requirements:

- Do **not** introduce a new role such as `BLOG_ADMIN`.
- Do **not** introduce `BLOG_AUTHOR` or any equivalent author role.
- The administrator is the only principal authorized to create, edit, delete,
  publish and unpublish blog posts.
- The administrator can view and manage **all** comments, regardless of status.

### 1.2 Anonymous visitor

Anonymous visitors need no account and no authentication. They can:

- View **published** blog posts.
- View **approved** comments.
- Submit comments **without registration or authentication**.

### 1.3 Explicitly excluded

- There is **no ordinary authenticated user** category in the blog access model.
- There is **no author role**. A post's `authorId` is creator metadata, not an
  authorization subject (§5).
- Ownership is never an authorization condition for blog operations.

## 2. JWT role claims and backend authorization

### 2.1 Token format **[Implemented]**

Roles are issued inside the access token in a `roles` claim. `JwtTokenProvider`
declares `CLAIM_ROLES = "roles"` and signs `.claim(CLAIM_ROLES, roles)`. Both
issuing paths (login and refresh, `AuthenticationService`) pass
`List.of("ROLE_" + user.getRole().name())`, so every value is the Spring
Security authority form:

```json
{
  "sub": "123",
  "roles": ["ROLE_ADMIN"],
  "email": "…",
  "mobile": "…",
  "mv": true,
  "iat": 1798450000,
  "exp": 1798453600
}
```

The only legitimate values are `ROLE_USER`, `ROLE_EXPERT` and `ROLE_ADMIN` —
exactly the three `UserRole` constants, each prefixed with `ROLE_`.

### 2.2 Extraction and authority mapping **[Implemented]**

- `JwtTokenProvider.verifyClaims(token)` verifies the **HS256 signature**, then
  the **expiration**, then the subject. Any failure returns `null`, so a token is
  never partially trusted. `verify(token)` retains its original subject-only
  behavior and delegates to `verifyClaims`.
- `readRoles` reads the `roles` claim and keeps **only** values that resolve to a
  declared `UserRole` in canonical `ROLE_<ENUM>` form (`normalizeRole`).
  Matching is exact and case-sensitive on the enum name; there is **no**
  prefixing, case-folding, or substring matching.
- `JwtAuthenticationFilter` maps those validated values straight to
  `SimpleGrantedAuthority` instances. It does not add or alter prefixes.

Rejected shapes yield **no authorities** rather than an error or an elevated
role: missing claim, null claim, non-list claim, empty list, null entries, blank
strings, and every unrecognized value.

### 2.3 Role validation is strict by design **[Implemented]**

An earlier revision of this module accepted any non-blank string from the claim
and prefixed `ROLE_` onto it in the filter. That was a privilege-escalation
vulnerability: a token asserting `"admin"` or `"ADMIN"` would have become
`ROLE_ADMIN`. Both halves are now closed — the provider validates against
`UserRole`, and the filter no longer prefixes.

Values confirmed **not** to produce an administrator authority:

| Claim value | Result |
|---|---|
| `ROLE_ADMIN` | `ROLE_ADMIN` (legitimate) |
| `admin`, `ADMIN`, `role_admin`, `ROLEADMIN` | rejected |
| `ROLE_UNKNOWN`, `ADMINISTRATOR`, `ROLE_ADMIN_X` | rejected |
| `ROLE_ADMINISTRATOR`, `xROLE_ADMIN`, `ROLE_Admin`, `ROLE_user` | rejected |
| `ROLE_`, `""`, `"   "` | rejected |

Whitespace around an otherwise valid value is trimmed; trimming cannot introduce
a role that was not already declared.

### 2.4 Account-status enforcement **[Implemented]**

Authorities come from the token, but the filter **still loads the user row** and
applies `UserService::isActive` (status `ACTIVE` and `deletedAt == null`) before
authenticating. A valid JWT therefore cannot authenticate a `BLOCKED` or
`DELETED` account.

### 2.5 Stale privileges after a role change **[Limitation]**

Because authorities are read from the token rather than the database, a role
change (for example demoting an administrator) does **not** take effect until the
access token expires. The access-token TTL is short (15 minutes by default), and
`/api/auth/otp/refresh` re-reads the role from the database and re-issues the
claim, so a refresh picks up the new role immediately.

There is currently **no** access-token versioning or revocation list. Refresh
tokens are revocable (`TokenService.revoke` / `revokeAllForUser`), but that does
not invalidate an already-issued access token. Reducing the stale window further
would require a new invalidation mechanism, which is out of scope here.

### 2.6 Frontend restrictions **[Implemented]**

- The frontend must **not** decode JWT tokens.
- The frontend must **not** determine authorization by parsing the JWT.
- No `blogAdmin` or equivalent authorization flag is exposed on any response.
- Backend authorization is the source of truth; frontend visibility is never a
  security control.

Consequence: the frontend cannot tell whether a visitor is an administrator
(§2.7), so blog management controls are rendered for every authenticated user and
the backend's `401`/`403` decides.

### 2.7 Administrator visibility in the UI **[Limitation]**

No endpoint exposes the caller's role to the client:

- `AuthResponseDto` (login/refresh) carries tokens, `userId` and TTL only.
- `UserProfileDto` (`GET /api/users/profile/me`) has no role field.
- The only role-returning endpoint, `GET /api/admin/users/{userId}/role`, is
  gated by `@PreAuthorize("hasRole('ADMIN')")` and requires an explicit user id —
  a user cannot use it to discover their own role.

Hiding admin controls behind a real role check is therefore **not possible
without an API contract change**, which this module does not introduce. Admin
controls remain visible to authenticated users; every administrative operation is
still enforced server-side (§4, §5, §9).

## 3. Blog post access rules

| Operation | Administrator | Anonymous |
|---|---|---|
| View published posts | Yes | Yes |
| View unpublished posts | Yes | No |
| Create posts | Yes | No |
| Edit posts | Yes | No |
| Delete posts | Yes | No |
| Publish posts | Yes | No |
| Unpublish posts | Yes | No |

Additional requirements:

- Unpublished posts (`DRAFT`, `PENDING_REVIEW`, `ARCHIVED`) must never be
  exposed to anonymous visitors — not by id, not by slug, not in any listing.
- The restriction is enforced by **backend services and API authorization**, not
  by frontend visibility.
- Post write operations require `UserRole.ADMIN`.
- Post ownership must **not** be used as an authorization condition.

"Publish" and "unpublish" are not separate endpoints; they are `PUT` updates of
`blogPostStatus`, already supported by the existing partial-update contract.

## 4. Comment access rules

| Operation | Administrator | Anonymous |
|---|---|---|
| View approved comments | Yes | Yes |
| View pending comments | Yes | No |
| View rejected comments | Yes | No |
| Submit comments | Yes | Yes |
| Moderate comments | Yes | No |
| Delete comments | Yes | No |

Additional requirements:

- Anonymous visitors can submit comments without authentication.
- Newly submitted anonymous comments enter the existing moderation workflow
  (created as `PENDING`, publicly visible only after approval).
- Anonymous visitors receive **only approved** comments in public responses.
- Administrators can view all comment statuses.
- **When an administrator requests a comment list, all statuses are included by
  default** (`PENDING`, `APPROVED`, `SPAM`/rejected). Administrators can also
  filter by status when needed.
- Comment moderation and deletion are protected by backend authorization.

Status vocabulary note: the existing `CommentStatus` enum is
`PENDING | APPROVED | SPAM | DELETED`. The decision text's "rejected" maps to
`SPAM` (the reject/reject-with-reason state); `DELETED` is a moderation outcome,
not a rejection. No new enum value is introduced.

## 5. Post `authorId` field

The existing `authorId` field is **retained**.

Requirements:

- Preserve `authorId` in `BlogPostModel`, `BlogPostDto`,
  `CreateBlogPostDto` (optional display-name snapshot) and
  `GET /posts/author/{authorId}`.
- It represents the user who created the post.
- It may be used for informational purposes, auditing, or identifying the
  creator.
- It must **not** be used as an ownership-based authorization rule.
- It must **not** allow non-administrators to edit or delete posts.

Do not remove this field merely because ownership-based authorization is no
longer applicable.

## 6. Anonymous comment submission

Anonymous comment submission is a **core feature**, not an out-of-scope item.

### 6.1 Accepted fields

| Field | Requirement |
|---|---|
| `authorName` | **Required** for anonymous submissions; `@Size(max = 120)` |
| `authorEmail` | Optional |
| `content` | **Required**; existing `@NotBlank @Size(max = 5000)` |
| `authorId` | `null` for anonymous comments |
| `blogPostId` | Required (existing) |
| `parentId` | Optional (existing) |
| `clientRequestId` | Optional idempotency key (existing) |

### 6.2 Requirements

- No user account or authentication is required.
- `authorName` must be validated and capped at 120 characters.
- `authorEmail` remains optional.
- The backend must accept a **null authenticated principal** for anonymous
  submission.
- Anonymous comment identity is derived from the **submitted display name**, not
  from an authenticated user. `BlogCommentModel.authorId` stays `null`.
- The existing moderation workflow is preserved: new comments are `PENDING`.
- For authenticated administrators submitting comments, the authenticated
  principal remains the identity source (display name from the principal,
  `authorId` set), as it is today.
- Anti-abuse capture (`ipAddress`, `userAgent`) continues to work for anonymous
  submissions.

## 7. Comment deletion

Only the blog administrator can delete comments.

Requirements:

- Comment deletion requires `UserRole.ADMIN`.
- Deletion is **permanent (hard delete)**: the comment row is physically removed
  from the database.
- Do **not** implement soft delete for this requirement.
- Remove ownership-based comment deletion authorization.
- Do not retain an alternative guest or author deletion path.

Verified: the current implementation is already a hard delete
(`blogCommentRepository.deleteById(id)` in `BlogCommentServiceImpl.deleteById`;
`BlogCommentModel` has no `@SQLDelete`, no `deletedAt`, no soft-delete flag), and
it already relinks orphaned children onto the deleted comment's parent. The
change required is the **authorization gate only** (`requireAuthorOrAdmin` →
`requireAdmin`).

## 8. Rate limiting for comment submission

### 8.1 Implemented behavior **[Implemented]**

A simple in-memory limiter guards anonymous comment submission.

- **Limit**: 5 submission requests per 10-minute window (defaults).
- **Applies to**: anonymous submissions only — both new comments **and** replies,
  since a reply is the same `POST /api/blog/comments` call carrying a `parentId`.
  Authenticated submissions are not throttled.
- **Mechanism**: `CommentSubmissionRateLimiter`, a sliding-window counter of
  submission instants held in process memory.
- **Configuration**: `benji.blog.comments` (`BlogCommentProperties`) —
  `max-anonymous-requests-per-window` (default 5) and `window-seconds`
  (default 600), overridable per environment through the same env-var pattern
  used elsewhere in `application.yaml`.
- **Violation**: HTTP **429**, with the `Retry-After` header and a
  `retryAfterSeconds` ProblemDetail property rendered by the existing
  `BenjiExceptionHandler` from `BenjiCustomException.CommentRateLimitedException`.
- **Enforcement point**: inside `BlogCommentServiceImpl.create`, before the post
  lookup, so a throttled request does no further work.

No IP address, `X-Forwarded-For` header, cookie, session, Redis, database
counter, or CAPTCHA is involved.

### 8.2 Scope and limitations **[Limitation]**

The limiter is **application-wide, not per-visitor**. Anonymous submissions carry
no authenticated identity, and IP-, cookie- and session-based identification are
excluded by this module's constraints, so **no per-client key exists**.

Consequences that must not be misread:

- The budget is **shared across all visitors**. One active commenter can exhaust
  it for everyone else within the window.
- The budget is **per application instance**. Each instance keeps its own
  counter; there is no shared state between instances.
- The counter is **not persisted**. It resets whenever the application restarts,
  clearing the limit.
- It provides **no per-user or per-visitor isolation**, and it is not a defense
  against a distributed flood.

It is flood protection for the application, not a per-client quota.

### 8.3 Frontend duplicate-submission prevention **[Implemented]**

Supplementary to §8, not a replacement. The comment form disables its submit
button immediately on submission, keeps it disabled while the request is pending,
and stays in a terminal "submitted" state after success so the same comment
cannot be sent twice. A failed submission re-enables the button for retry. The
same applies to replies. Each submission also carries a `clientRequestId`, so a
retry reusing that id returns the original comment rather than creating a
duplicate.

## 9. HTTP authorization behavior

| Condition | Status | Notes |
|---|---|---|
| Write to an admin-only endpoint with no valid authentication | `401` | ProblemDetail; `Authentication is required` |
| Authenticated non-admin calling an admin-only endpoint | `403` | ProblemDetail; `Administrator role is required` |
| Anonymous or non-admin requesting an unpublished post / non-approved comment | `404` | Uniform `ResourceNotFoundException`; must not reveal that the resource exists |
| Anonymous comment submission over the rate limit | `429` | `Retry-After` header + `retryAfterSeconds` PropertyDetail property (§8.1) |
| Valid administrator token on any endpoint | `200` / `201` / `204` | Per operation |

Rules:

- Authorization is decided in the **service layer** from the verified principal's
  authorities, never from a request parameter or body field.
- `404` (not `403`) for invisible resources, so anonymous callers cannot probe
  for the existence of unpublished posts or unmoderated comments.
- The existing `SecurityConfig` rules (`GET /api/blog/** → permitAll`,
  `/api/blog/** → authenticated`) already produce the `401`/`403` split for
  writes. Two rules must change: `POST /api/blog/comments` moves to `permitAll`
  (anonymous submission), and the admin-only writes stay `authenticated` with
  the role check in the service layer.

## 10. Endpoint classification

All endpoints below exist in `BlogController` (`/api/blog`); none are invented.

### 10.1 Public — identical response for every caller

| Method | Path | Behavior |
|---|---|---|
| GET | `/api/blog/posts` | Published posts only, newest first, paginated (`status` filter honored for admins only) |
| GET | `/api/blog/posts/author/{authorId}` | Published posts by that creator, unpaginated `List` |

### 10.2 Public — dual visibility (admin sees more)

| Method | Path | Anonymous | Administrator |
|---|---|---|---|
| GET | `/api/blog/posts/{id}` | Published only, else `404` | Any status |
| GET | `/api/blog/posts/slug/{slug}` | Published only, else `404` | Any status |
| GET | `/api/blog/comments/post/{blogPostId}` | Approved only, paginated | **All statuses by default**, paginated; optional `status` filter |
| GET | `/api/blog/comments/post/{blogPostId}/all` | Approved only | All statuses |
| GET | `/api/blog/comments/thread/{rootCommentId}` | Approved only | All statuses in the thread |
| GET | `/api/blog/comments/{id}` | Approved only, else `404` | Any status |
| POST | `/api/blog/comments` | **Accepted** — creates a `PENDING` comment with `authorId = null` | Accepted — identity from the principal |

### 10.3 Administrator-only

| Method | Path | Behavior |
|---|---|---|
| POST | `/api/blog/posts` | Create; `authorId` stamped from the principal |
| PUT | `/api/blog/posts/{id}` | Edit / publish / unpublish (partial update) |
| DELETE | `/api/blog/posts/{id}` | Hard delete; cascades the post's comments |
| PATCH | `/api/blog/comments/{id}/moderate` | Set `status` + optional `note` |
| DELETE | `/api/blog/comments/{id}` | Hard delete; relinks orphaned children |

Every §10.3 endpoint returns `401` without a valid token and `403` for an
authenticated non-admin (§9).

## 11. Finalized decisions

The following were unresolved in the previous revision and are now **settled**.
They are recorded here as decisions, not as open questions.

| ID | Decision |
|---|---|
| **D1** | Use the existing `UserRole.ADMIN`. Roles are included in the JWT (`roles` claim) and extracted by the backend; no `BLOG_ADMIN` or author role is introduced. |
| **D2** | Administrators see **all** comment statuses by default; they can additionally filter by status. |
| **D3** | An anonymous comment requires a display name and content; email is optional. |
| **D4** | Only administrators can delete comments, using **permanent (hard) delete**. |
| **D5** | Retain post `authorId` as creator information — **not** an authorization condition. |
| **D6** | Backend rate limiting (§8.1) plus frontend duplicate-submission prevention (§8.3). |

## 12. Gap analysis — resolved

Every gap listed in the pre-implementation revision has been closed. Recorded
here so the audit trail is complete; each was verified in source before the fix.

| ID | Former gap | Resolution |
|---|---|---|
| G-1 | The `roles` claim was written but never read back | `JwtTokenProvider.verifyClaims` returns subject + roles |
| G-2 | Authorities came from the database row, not the claim | `JwtAuthenticationFilter` maps the validated claim to authorities |
| G-3 | Anonymous comment submission rejected with `401` | `create` accepts a null principal (§6) |
| G-4 | No guest identity fields on the comment DTO | `authorName` / `authorEmail` added (§6.1) |
| G-5 | `POST /api/blog/comments` required authentication | Moved to `permitAll` in `SecurityConfig` |
| G-6 | No guest display-name validation | `@Size(max = 120)` + service-level required check |
| G-7 | Post writes gated by ownership | `requireAdmin` on create/update/delete |
| G-8 | Comment deletion gated by ownership | `requireAdmin`; `requireAuthorOrAdmin` removed |
| G-9 | Post reads hard-filtered to `PUBLISHED` | Admin-aware `findById` / `findBySlug` / `findByAuthorId` |
| G-10 | Comment reads hard-filtered to `APPROVED` | Admin-aware reads with optional `status` filter |
| G-11 | No rate limiting on comment submission | `CommentSubmissionRateLimiter` + `BlogCommentProperties` (§8) |

Two entries were confirmed as **non-gaps** and required no change:

- Comment deletion was already a physical delete (no `@SQLDelete`, no soft-delete
  flag); only the authorization gate was wrong.
- Post `authorId` was already present and populated; it is retained as creator
  metadata (§5).

### 12.1 Fixed during the JWT security audit

The first implementation of §2 accepted **any** non-blank string from the `roles`
claim and prefixed `ROLE_` onto it in the filter. A token asserting `"admin"` or
`"ADMIN"` would therefore have become `ROLE_ADMIN` — a privilege-escalation path.
Closed by validating claim values against `UserRole` in `normalizeRole` and
removing the prefixing step from the filter (§2.3).

## 13. Remaining open decisions

D1–D6 (§11) are finalized. The decisions that were open before implementation are
also settled:

| Former ID | Outcome |
|---|---|
| O-1 (client IP resolution) | **Withdrawn** — IP-based keying is excluded; the limiter is application-wide (§8.2) |
| O-2 (throttle storage) | **Settled** — in-process memory, no datastore (§8.1) |
| O-3 (default limits) | **Settled** — 5 requests / 600 s, configurable via `benji.blog.comments` |
| O-4 (admin-flag exposure) | **Withdrawn** — no authorization flag is added to any response (§2.6) |

What genuinely remains open:

- **Stale privileges after a role change (§2.5).** A demoted administrator keeps
  `ROLE_ADMIN` until the access token expires (15 minutes by default) or is
  refreshed. Closing this needs access-token versioning or a revocation list —
  a new invalidation mechanism, deliberately not introduced here.
- **Administrator visibility in the UI (§2.7).** Requires exposing the caller's
  role through the auth or profile response, which this module does not do.
  Deferred as an API contract change.

## 14. Out of scope

- Comment reactions (no endpoints exist; `likesCount` stays a server-managed
  counter).
- Post search endpoint (the frontend filters the current page locally).
- Pagination of `GET /posts/author/{authorId}` (currently an unpaginated `List`).
- Introducing any new role, user category, or role hierarchy (§1.3).
- CAPTCHA (§8 — explicitly not mandatory).
- IP-, cookie- or session-keyed rate limiting, and any distributed or persisted
  limiter (§8.2).
- Access-token revocation or versioning (§2.5).
- Exposing the caller's role to the client (§2.7).