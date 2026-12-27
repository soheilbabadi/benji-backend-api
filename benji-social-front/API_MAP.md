# Blog API Map

Discovered from the live backend OpenAPI spec at
`http://localhost:8080/v3/api-docs` (Swagger UI: `http://localhost:8080/swagger-ui/index.html`).

All endpoints live under `/api/blog`. **GET** endpoints are public. **Write**
endpoints (`POST`/`PUT`/`DELETE`/`PATCH`) require a valid **Bearer** access
token and enforce author ownership (or `ROLE_ADMIN`) server-side.

No security scheme is declared in the OpenAPI `components.securitySchemes`
(empty), but the backend's `SecurityConfig` requires `Authorization: Bearer <token>`
for writes and returns `401` otherwise. The frontend `src/lib/axios.ts` interceptor
attaches the stored token automatically.

## Posts

| Method | Path | Auth | Query | Body | Success |
|---|---|---|---|---|---|
| GET | `/api/blog/posts` | public | `status` (optional), `page` (default 0), `size` (default 10) | — | 200 `Page<BlogPostDto>` |
| GET | `/api/blog/posts/{id}` | public | — | — | 200 `BlogPostDto` |
| GET | `/api/blog/posts/slug/{slug}` | public | — | — | 200 `BlogPostDto` |
| GET | `/api/blog/posts/author/{authorId}` | public | — | — | 200 `List<BlogPostDto>` |
| POST | `/api/blog/posts` | Bearer | — | `CreateBlogPostDto` | 201 `BlogPostDto` |
| PUT | `/api/blog/posts/{id}` | Bearer | — | `UpdateBlogPostDto` | 200 `BlogPostDto` |
| DELETE | `/api/blog/posts/{id}` | Bearer | — | — | 204 |

> Notes:
> - Only `PUBLISHED` posts are returned to anonymous/regular users; the `status`
>   filter is honored for `ROLE_ADMIN` only.
> - `GET /posts/{id}` returns only published posts to non-admins.

## Comments

| Method | Path | Auth | Query | Body | Success |
|---|---|---|---|---|---|
| GET | `/api/blog/comments/post/{blogPostId}` | public | `page` (default 0), `size` (default 10) | — | 200 `Page<BlogCommentDto>` |
| GET | `/api/blog/comments/post/{blogPostId}/all` | public | — | — | 200 `List<BlogCommentDto>` |
| GET | `/api/blog/comments/thread/{rootCommentId}` | public | — | — | 200 `List<BlogCommentDto>` |
| GET | `/api/blog/comments/{id}` | public | — | — | 200 `BlogCommentDto` |
| POST | `/api/blog/comments` | Bearer | — | `CreateBlogCommentDto` | 201 `BlogCommentDto` |
| PATCH | `/api/blog/comments/{id}/moderate` | Bearer | `status`, `note` (optional) | — | 204 |
| DELETE | `/api/blog/comments/{id}` | Bearer | — | — | 204 |

> Notes:
> - Comment **author is derived from the JWT principal**, not the body. There is
>   **no anonymous/guest comment support** (no name/email fields) — creating a
>   comment requires an authenticated user.
> - Moderation `status` accepts: `APPROVED`, `SPAM`, `DELETED` (a `PENDING`
>   comment is the default state). Rejection = setting `SPAM`/`DELETED`.

## Request/Response models

### `BlogPostDto`
```json
{
  "id": "string",
  "title": "string",
  "slug": "string",
  "content": "string",
  "authorId": "string",
  "authorName": "string",
  "tags": ["string"],
  "categories": ["string"],
  "attachmentIds": ["string"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED",
  "views": 0,
  "createdAt": "2026-01-01T00:00:00Z",
  "updatedAt": "2026-01-01T00:00:00Z"
}
```

### `BlogCommentDto`
```json
{
  "id": "string",
  "blogPostId": "string",
  "authorId": "string",
  "authorName": "string",
  "content": "string",
  "parentId": "string|null",
  "rootCommentId": "string|null",
  "topLevel": true,
  "depth": 0,
  "repliesCount": 0,
  "status": "PENDING | APPROVED | SPAM | DELETED",
  "edited": false,
  "createdAt": "2026-01-01T00:00:00Z",
  "updatedAt": "2026-01-01T00:00:00Z"
}
```

### `CreateBlogPostDto`
```json
{
  "title": "string (required, non-blank)",
  "content": "string",
  "tags": ["string"],
  "categories": ["string"],
  "attachmentIds": ["string"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED",
  "authorName": "string (optional)"
}
```

### `UpdateBlogPostDto`
```json
{
  "title": "string",
  "content": "string",
  "tags": ["string"],
  "categories": ["string"],
  "attachmentIds": ["string"],
  "blogPostStatus": "DRAFT | PENDING_REVIEW | PUBLISHED | ARCHIVED"
}
```

### `CreateBlogCommentDto`
```json
{
  "blogPostId": "string (required)",
  "content": "string (required)",
  "parentId": "string|null",
  "clientRequestId": "string (optional, idempotency)"
}
```

### Spring `Page<T>` envelope (paginated lists)
```json
{
  "content": [],
  "totalElements": 0,
  "totalPages": 0,
  "number": 0,
  "size": 10,
  "first": true,
  "last": true,
  "empty": true
}
```

## Not implemented (not in Swagger)
- **Reactions** (like/dislike): no reaction endpoints exist in the backend blog
  API. Per the "only use endpoints in Swagger" constraint, reactions are **omitted**.
- **Anonymous comments**: the comment create DTO has no name/email fields; the
  author is always the authenticated user. A clear "log in to comment" message is
  shown to anonymous users instead.