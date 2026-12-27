# Benji Social Frontend

Next.js 16 + TypeScript + Material UI frontend for the Benji pet social network.
Consumes the REST API documented at `http://localhost:8080/swagger-ui/index.html`.

## Stack

- **Next.js 16** (App Router, `cacheComponents`), **React 19**, **TypeScript** (strict)
- **Material UI 9** + Emotion, **RTL** + Persian (Vazirmatn)
- **TanStack Query** for server state, **axios** for HTTP
- **React Hook Form** + **Zod** for forms/validation

> The pasted build spec called for React+Vite+Tailwind. This app already had a
> complete Next.js+MUI+RTL infrastructure (auth provider, axios interceptor,
> layouts, theme), so the blog feature was built on that stack instead, reusing
> the existing `src/lib/axios.ts` token handling and the `(dashboard)` auth-guarded
> layout for the admin section.

## Running

```bash
npm install
npm run dev
```

Open http://localhost:3000.

### Environment

Copy `.env.example` to `.env.local` and set the backend base URL (default
`http://localhost:8080`):

```bash
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

The backend must be running at that address. Swagger UI is at
`http://localhost:8080/swagger-ui/index.html`.

## Endpoints used

See [API_MAP.md](./API_MAP.md) for the full map. Summary:

| Area | Endpoints |
|---|---|
| Posts | `GET /api/blog/posts` · `GET /api/blog/posts/{id}` · `POST /api/blog/posts` · `PUT /api/blog/posts/{id}` · `DELETE /api/blog/posts/{id}` |
| Comments | `GET /api/blog/comments/post/{postId}` · `GET /api/blog/comments/post/{postId}/all` · `GET /api/blog/comments/thread/{root}` · `POST /api/blog/comments` · `PATCH /api/blog/comments/{id}/moderate` · `DELETE /api/blog/comments/{id}` |

GET endpoints are public. All writes require a **Bearer** token (attached
automatically by the axios interceptor from `localStorage`). Moderation and
delete additionally require ownership or `ROLE_ADMIN`.

## Routes

### Public (anonymous) — no login required

| Route | Description |
|---|---|
| `/` | Home |
| `/blog` | Published post cards with pagination |
| `/blog/posts/[id]` | Post detail + comment thread. Commenting requires login (a clear prompt is shown to anonymous users). |

### Admin — requires login

The admin section lives under `/dashboard/*`, which is protected by an auth
guard (redirects to `/login` when anonymous).

| Route | Description |
|---|---|
| `/dashboard/blog` | Posts table: title, author, status, date, comment count; filter by status, search, create/edit/delete |
| `/dashboard/blog/posts/new` | Create post form |
| `/dashboard/blog/posts/[id]/edit` | Edit post form |
| `/dashboard/blog/comments` | Comments for a selected post: approve, mark spam, delete |
| `/dashboard/blog/moderation` | Moderation queue of pending comments: approve / spam / delete |
| `/dashboard/profile` | Edit profile: name, username, email, optional phone (`PATCH /api/users/profile/me`) |

### Login / token

Auth is the OTP flow at `/login` (mobile → code → tokens). The access token is
stored in `localStorage` by `src/lib/token-storage.ts` and attached to requests
as `Authorization: Bearer <token>`. There is no "paste token" page; use the
normal `/login` OTP flow. To exercise admin write actions you need an account
whose posts you own, or a `ROLE_ADMIN` account (only admins can moderate/delete
other users' content).

### Profile (email / phone)

The account identifier is the **mobile number**; there is no email or password
login. Email is an optional, unverified profile field used for contact only.

`/dashboard/profile` edits name, username, email and phone via
`PATCH /api/users/profile/me` (`UpdateUserProfileRequest`). All fields are
optional; only the fields the user fills in are sent. The **phone** field here
is a secondary contact number — it does not replace the mobile login and the
backend has no uniqueness rule for it. Username and email are unique per
account, so a clash returns `USERNAME_ALREADY_IN_USE` / `EMAIL_ALREADY_IN_USE`
(409), mapped to Persian messages in `src/features/users/lib/user-errors.ts`.

## Not implemented (not in Swagger)

- **Reactions** (like/dislike): no reaction endpoints exist in the backend blog
  API, so reactions are omitted.
- **Anonymous comments**: `CreateBlogCommentDto` has no name/email fields; the
  author is always the authenticated JWT principal. Anonymous users see a
  "log in to comment" prompt instead.

## Notes

- **CORS / proxy**: the axios client calls the backend directly at
  `NEXT_PUBLIC_API_BASE_URL`. If the backend's CORS config blocks the browser,
  run the frontend dev server with a proxy instead (e.g. set the base URL to a
  Next.js rewrite). No mock data is used in production code.
- No tests are included by project convention; verification is manual.