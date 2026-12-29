# Blog API Map

Verified against the backend source (`social.benji.benji_backend_api.blog`).
All endpoints live under `/api/blog`. **GET** endpoints are public
(`SecurityConfig`); every **write** endpoint requires a valid **Bearer**
access token and enforces author ownership (or `ROLE_ADMIN`) server-side.

The frontend `src/lib/axios.ts` interceptor attaches the stored token
automatically. The caller identity always comes from the verified JWT
principal — never from a request body.

## Posts

| Method | Path | Auth | Query | Body | Success |
|---|---|---|---|---|---|
| GET | `/api/blog/posts` | public | `status` (optional), `page` (default 0), `size` (default 10, max 100) | — | 200 `Page<BlogPostDto>` |
| GET | `/api/blog/posts/{id}` | public | — | — | 200 `BlogPostDto` |
| GET | `/api/blog/posts/slug/{slug}` | public | — | — | 200 `BlogPostDto` |
| GET | `/api/blog/posts/author/{authorId}` | public | — | — | 200 `List<BlogPostDto>` |
| POST | `/api/blog/posts` | Bearer | — | `CreateBlogPostDto` | 201 `BlogPostDto` |
| PUT | `/api/blog/posts/{id}` | author/admin | — | `UpdateBlogPostDto` | 200 `BlogPostDto` |
| DELETE | `/api/blog/posts/{id}` | author/admin | — | — | 204 |

> Notes:
> - Only `PUBLISHED` posts are returned to anonymous/regular users; the `status`
>   filter is honored for `ROLE_ADMIN` only.
> - `GET /posts/{id}`, `/posts/slug/{slug}` and `/posts/author/{authorId}`
>   return only published posts.
> - `page` must be ≥ 0 and `size` between 1 and 100.
> - `PUT` is a **partial update**: only non-null fields are applied; slug,
>   author identity, counters and timestamps are server-managed.

## Comments

| Method | Path | Auth | Query | Body | Success |
|---|---|---|---|---|---|
| GET | `/api/blog/comments/post/{blogPostId}` | public | `page` (default 0), `size` (default 10, max 100) | — | 200 `Page<BlogCommentDto>` |
| GET | `/api/blog/comments/post/{blogPostId}/all` | public | — | — | 200 `List<BlogCommentDto>` |
| GET | `/api/blog/comments/thread/{rootCommentId}` | public | — | — | 200 `List<BlogCommentDto>` |
| GET | `/api/blog/comments/{id}` | public | — | — | 200 `BlogCommentDto` |
| POST | `/api/blog/comments` | Bearer | — | `CreateBlogCommentDto` | 201 `BlogCommentDto` |
| PATCH | `/api/blog/comments/{id}/moderate` | **ROLE_ADMIN** | `status` (required), `note` (optional) | — | 204 |
| DELETE | `/api/blog/comments/{id}` | author/admin | — | — | 204 |

> Notes:
> - Comment **author is derived from the JWT principal**, not the body. There
>   is **no anonymous/guest comment support** — creating a comment requires an
>   authenticated user.
> - **Every public comment read path returns only `APPROVED` comments.** New
>   comments are created as `PENDING` and are therefore invisible to the
>   frontend until an admin approves them (moderation is admin-only, and the
>   frontend cannot read the current user's role).
> - Moderation `status` accepts: `APPROVED`, `SPAM`, `DELETED`.
> - `clientRequestId` provides idempotent comment submission: a repeated value
>   returns the original comment.
> - Deleting a comment relinks its children onto the deleted comment's parent
>   (or promotes them to thread roots).

## Request/Response models

### `BlogPostDto`
```json
{
  "id": "string",
  "slug": "string",
  "title": "string",
  "excerpt": "string|null",
  "coverImageUrl": "string|null",
  "content": "string",
  "authorId": "string",
  "authorName": "string",
  "tags": ["string"],
  "categories": ["string"],
  "attachmentIds": ["string"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED",
  "views": 0,
  "commentsCount": 0,
  "likesCount": 0,
  "featured": false,
  "published": true,
  "publishedAt": "2026-01-01T00:00:00Z|null",
  "scheduledFor": "2026-01-01T00:00:00Z|null",
  "readingTimeMinutes": 6,
  "createdAt": "2026-01-01T00:00:00Z",
  "updatedAt": "2026-01-01T00:00:00Z"
}
```

### `BlogCommentDto`
```json
{
  "id": "string",
  "blogPostId": "string",
  "authorId": "string|null",
  "authorName": "string",
  "authorEmail": "string|null",
  "authorAvatarUrl": "string|null",
  "content": "string",
  "parentId": "string|null",
  "rootCommentId": "string|null",
  "topLevel": true,
  "depth": 0,
  "repliesCount": 0,
  "status": "PENDING | APPROVED | SPAM | DELETED",
  "moderationNote": "string|null",
  "moderatedBy": "string|null",
  "moderatedAt": "2026-01-01T00:00:00Z|null",
  "edited": false,
  "createdAt": "2026-01-01T00:00:00Z",
  "updatedAt": "2026-01-01T00:00:00Z"
}
```

### `CreateBlogPostDto`
```json
{
  "title": "string (required, non-blank, max 300)",
  "content": "string (required, non-blank)",
  "tags": ["string (max 20 items, each max 50)"],
  "categories": ["string (max 10 items, each max 50)"],
  "attachmentIds": ["string (max 50)"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED (defaults to DRAFT)",
  "authorName": "string (optional, max 120)"
}
```

### `UpdateBlogPostDto` (partial — every field optional)
```json
{
  "title": "string (max 300)",
  "content": "string",
  "tags": ["string (max 20, each max 50)"],
  "categories": ["string (max 10, each max 50)"],
  "attachmentIds": ["string (max 50)"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED"
}
```

### `CreateBlogCommentDto`
```json
{
  "blogPostId": "string (required)",
  "content": "string (required, max 5000)",
  "parentId": "string|null (optional; immediate parent)",
  "clientRequestId": "string (optional, max 100; idempotency key)"
}
```

### Spring `Page<T>` envelope (paginated lists)
```json
{
  "content": [],
  "totalElements": 0,
  "totalPages": 0,
  "size": 10,
  "number": 0,
  "numberOfElements": 0,
  "first": true,
  "last": true,
  "empty": true
}
```

## Not implemented (no backend support)
- **Reactions** (like/dislike): no reaction endpoints exist. `likesCount` is
  a server-managed counter with no write path.
- **Anonymous comments**: the comment create DTO has no name/email fields; the
  author is always the authenticated user. A "log in to comment" message is
  shown to anonymous users.
- **Role detection**: the backend does not expose the user's role in the auth
  response or profile DTO, so the UI cannot gate admin features on role. Admin
  actions are shown to authenticated users; the backend enforces authorization
  (non-admins receive 403, surfaced as a Persian message).
- **Pending-comment queue**: no endpoint exposes PENDING comments to the
  frontend, so moderation can only act on already-approved comments.