name: benji-frontend-architecture
description: Enforces the architectural standards, separation of concerns, coding conventions, API integration, validation, UI development, and MUI usage rules for the Benji Social frontend. Use this skill whenever creating, modifying, reviewing, or refactoring frontend code, especially any code that uses Material UI.
---

# Benji Social Frontend Architecture

## 1. Project Technology Stack

The frontend application MUST use the following technologies:

- Next.js 16 with App Router
- TypeScript (strict mode)
- React
- Material UI (MUI) — primary UI library
- Emotion for MUI styling
- Axios for HTTP communication
- TanStack Query for server-state management
- React Hook Form for form management
- Zod for data validation
- MUI Icons
- ESLint

Do not introduce alternative libraries for these responsibilities without explicit approval.

---

## 2. Core Architectural Principles

The following principles are mandatory across ALL features and modules:

1. Separation of Concerns
2. Single Responsibility Principle
3. Dependency Inversion
4. Feature-based Architecture
5. Reusability
6. Type Safety
7. Maintainability
8. Explicit Dependencies
9. No unnecessary abstractions
10. Consistent coding conventions

These rules apply to the entire application without exceptions.

---

## 3. Mandatory Layer Separation

Every feature MUST separate the following responsibilities.

### 3.1 API Service Layer
Location: `features/{feature}/api/`

Responsibilities:
- Communicate with backend APIs
- Define HTTP requests
- Handle request parameters and payloads
- Return properly typed API responses
- Use the shared Axios instance
- Keep API endpoint definitions separate when appropriate

Rules:
- MUST NOT contain UI logic
- MUST NOT depend on React components or Material UI
- MUST NOT contain form validation logic
- MUST NOT manage React state
- MUST NOT display notifications or dialogs
- MUST NOT access browser storage directly
- Do not duplicate HTTP configuration across services

Services must be reusable independently of the presentation layer.

### 3.2 Validation Layer
Location: `features/{feature}/validation/`

Responsibilities:
- Define Zod schemas
- Validate user input and form data
- Define reusable validation rules
- Provide schemas for create and update operations

Rules:
- Validation MUST be independent of API services and UI components
- Do not implement validation rules inside components
- Reuse common validation schemas where appropriate
- Use Zod inference to derive types when appropriate
- Do not duplicate validation rules across components

### 3.3 Types and DTO Layer
Location: `features/{feature}/types/`

Responsibilities:
- Define backend request DTOs and response DTOs
- Define domain-specific TypeScript types
- Define UI-specific models when they differ from backend contracts

Rules:
- Avoid using `any`
- Prefer explicit interfaces and types
- Do not mix API response models with presentation-specific models when their responsibilities differ
- Do not invent backend fields or response structures
- Follow actual backend API contracts

### 3.4 Hooks Layer
Location: `features/{feature}/hooks/`

Responsibilities:
- Integrate API services with TanStack Query
- Define queries and mutations
- Manage loading and error states
- Handle cache invalidation
- Define reusable feature-specific data hooks

Rules:
- Components MUST NOT call Axios directly
- Components MUST NOT call API service methods directly
- API requests MUST be accessed through appropriate hooks
- Query keys must be centralized and consistent
- Use appropriate cache invalidation after mutations
- Avoid duplicating query logic

### 3.5 Presentation Layer
Location: `features/{feature}/components/`

Responsibilities:
- Display information
- Handle user interactions
- Render forms and visual elements
- Compose reusable UI components

Rules:
- Use Material UI as the primary component library
- Components MUST NOT contain direct HTTP requests
- Components MUST NOT contain API endpoint definitions
- Components MUST NOT implement business logic that belongs in services or hooks
- Components MUST NOT contain inline Zod validation schemas
- Reuse shared components whenever appropriate
- Keep components focused and reasonably small
- Separate reusable presentation components from feature-specific components

### 3.6 Pages Layer
Location: `features/{feature}/pages/`

Responsibilities:
- Compose feature components
- Coordinate page-level interactions
- Connect feature hooks to presentation components

Rules:
- Pages MUST NOT implement API communication
- Pages MUST NOT contain duplicated business logic
- Pages MUST NOT become large monolithic components
- Keep page composition simple

---

## 4. Global Application Architecture

Standard structure:

```text
src/
├── app/
│   ├── (public)/
│   ├── (auth)/
│   ├── dashboard/
│   ├── layout.tsx
│   └── providers.tsx
│
├── components/
│   ├── common/
│   ├── layout/
│   ├── forms/
│   └── ui/
│
├── features/
│   ├── pets/
│   ├── users/
│   ├── health/
│   ├── vaccines/
│   ├── medications/
│   ├── nutrition/
│   ├── activity/
│   ├── grooming/
│   ├── lost-found/
│   ├── adoption/
│   ├── consultations/
│   └── blog/
│
├── lib/
│   ├── axios.ts
│   ├── query-client.ts
│   └── utils.ts
│
├── providers/
├── theme/
├── types/
└── config/
```

Each feature MUST follow the same internal architectural conventions.

Example:

```text
features/pets/
├── api/
│   ├── pets.service.ts
│   └── pets.endpoints.ts
│
├── validation/
│   └── pet.schema.ts
│
├── types/
│   ├── pet.types.ts
│   ├── pet.dto.ts
│   └── pet.models.ts
│
├── hooks/
│   ├── use-pets.ts
│   └── use-pet-mutations.ts
│
├── components/
│   ├── PetList.tsx
│   ├── PetCard.tsx
│   ├── PetForm.tsx
│   └── PetDetails.tsx
│
├── pages/
│   └── PetsPage.tsx
│
└── index.ts
```

Do not create unnecessary files or folders for features that do not need them. However, the separation of responsibilities MUST always be maintained.

---

## 5. API Communication Standards

All backend communication MUST follow a centralized HTTP architecture.

### Axios Configuration

Create one shared Axios instance.

Responsibilities:
- Configure API base URL through environment variables
- Configure default headers
- Handle authentication headers
- Handle common HTTP errors
- Configure request and response interceptors when necessary
- Avoid duplicated configuration

### Service Example

```typescript
export const petsService = {
  getAll: async (): Promise<PetDto[]> => {
    const response = await apiClient.get<PetDto[]>('/pets');
    return response.data;
  },

  getById: async (id: string): Promise<PetDto> => {
    const response = await apiClient.get<PetDto>(`/pets/${id}`);
    return response.data;
  },

  create: async (data: CreatePetDto): Promise<PetDto> => {
    const response = await apiClient.post<PetDto>('/pets', data);
    return response.data;
  },
};
```

The example illustrates the architecture only. Actual endpoints and response contracts MUST be obtained from the existing backend implementation or API documentation.

---

## 6. Form and Validation Standards

All forms MUST use:

- React Hook Form
- Zod
- The React Hook Form Zod resolver (`@hookform/resolvers/zod`)
- Material UI inputs wired through `<Controller>` (or `useController`)

Validation schemas MUST be defined outside UI components.

Example:

```typescript
export const petSchema = z.object({
  name: z.string().min(1),
  species: z.string().min(1),
});

export type PetFormValues = z.infer<typeof petSchema>;
```

Form components are responsible for:
- Rendering fields
- Displaying validation messages
- Handling user interactions
- Submitting validated data through the appropriate feature hook

Do not mix validation definitions, API communication, and UI rendering in one file.

**MUI + RHF rule:** never manually wire `value` / `onChange` on MUI inputs when RHF is in use. Always use `<Controller name="..." control={control} render={({ field, fieldState }) => ( <TextField {...field} error={!!fieldState.error} helperText={fieldState.error?.message} /> )} />`.

---

## 7. State Management

Use the following rules:

- TanStack Query: Server state
- React state: Local component state
- React Hook Form: Form state
- Context API: Shared application state only when appropriate

Do not introduce Redux or another global state library without explicit approval.

Do not use TanStack Query as a replacement for local UI state.

---

## 8. Next.js and React Standards

- Use App Router
- Prefer Server Components by default
- Use Client Components only when browser APIs, React hooks, or client-side interactions are required
- Add `"use client"` only where necessary
- Any component that renders an interactive MUI component (Button with onClick, TextField with value, Dialog, Menu, etc.) MUST be a Client Component
- Avoid unnecessary client-side rendering
- Keep server/client boundaries explicit
- Avoid duplicating server and client responsibilities
- Use proper loading and error boundaries
- Use Next.js conventions for routing and layouts

---

## 9. Material UI and Design Standards

Material UI MUST be the primary UI library.

Requirements:
- Use a centralized MUI theme (`src/theme/`)
- Support RTL
- Support Persian language and typography
- Support responsive layouts (mobile-first)
- Use reusable theme tokens
- Maintain consistent spacing and typography
- Use MUI components instead of creating unnecessary custom equivalents
- Avoid arbitrary inline styling
- Prefer theme-based styling and reusable styled components
- Use MUI Icons consistently

For detailed MUI rules, see **Section 18** and **Section 19** below.

---

## 10. Authentication and Security

- Follow the backend authentication contract
- Use Bearer Token authentication where required
- Centralize authentication header handling
- Never hardcode credentials, tokens, or secrets
- Use environment variables for configuration
- Do not expose server-only secrets to client-side code
- Handle unauthorized responses consistently
- Do not assume that hiding a UI element replaces backend authorization

---

## 11. Error Handling

Implement centralized error handling.

Requirements:
- Handle common HTTP errors centrally
- Handle feature-specific errors at the appropriate layer
- Keep user-facing messages separate from technical error details
- Avoid exposing backend stack traces
- Do not display notifications from API service methods
- Provide consistent loading, success, and error feedback through the presentation layer
- Use MUI `Snackbar` / `Alert` for user-facing feedback
- Use MUI `Skeleton` for loading states where appropriate

---

## 12. Coding Standards

- TypeScript strict mode MUST remain enabled
- Avoid `any`
- Avoid unnecessary type assertions
- Avoid duplicated code
- Use meaningful names
- Keep functions focused
- Follow existing naming conventions
- Prefer composition over inheritance
- Do not introduce unnecessary abstractions
- Do not create generic utilities without a real reuse requirement
- Do not modify unrelated files
- Do not silently change existing application behavior

---

## 13. Backend Integration Rules

The backend is the source of truth for API contracts.

Before implementing a feature:

1. Inspect the existing backend API implementation
2. Identify available endpoints
3. Inspect request DTOs
4. Inspect response DTOs
5. Identify authentication requirements
6. Identify validation and business rules
7. Implement frontend integration based on actual contracts

NEVER:
- Invent API endpoints
- Assume response structures
- Invent request properties
- Replace backend business rules with frontend assumptions
- Modify backend contracts without explicit authorization

Frontend validation improves user experience but does not replace backend validation.

---

## 14. Development Workflow

Before implementing any feature:

1. Inspect the existing project structure
2. Read and understand existing implementations
3. Identify the affected feature modules
4. Check whether reusable components or utilities already exist
5. Follow the established architecture
6. Implement each responsibility in its appropriate layer
7. Avoid unnecessary dependencies
8. Review all changes for architectural consistency

When modifying existing features:
- Preserve existing functionality
- Avoid unrelated refactoring
- Maintain backward compatibility where required
- Reuse existing implementations whenever appropriate

---

## 15. Mandatory Architecture Review

Before considering any task complete, verify:

- [ ] API communication is isolated in service files
- [ ] Validation schemas are isolated from UI components
- [ ] DTOs and domain types are explicitly defined
- [ ] TanStack Query hooks manage API interactions
- [ ] Components do not call Axios or services directly
- [ ] Presentation components do not contain business logic
- [ ] Pages only compose and coordinate components
- [ ] Shared HTTP configuration is centralized
- [ ] Material UI conventions are followed (see Section 20)
- [ ] TypeScript strictness is preserved
- [ ] No duplicated implementation has been introduced
- [ ] Existing backend contracts have been respected
- [ ] All architectural rules apply consistently across features

If an implementation violates these rules, correct it before completing the task.

---

## 16. Final Instruction (Architecture)

Architectural consistency is mandatory across the entire Benji Social frontend. No feature, page, component, service, or module is exempt from these rules. Do not sacrifice separation of concerns for implementation speed.

When an existing implementation conflicts with these standards, identify the conflict and apply the smallest safe correction. Do not introduce architectural changes outside the scope of the requested task without explicit approval.

The primary goal is a maintainable, modular, scalable, and type-safe frontend that can evolve alongside the Benji Social backend.

---

## 17. Material UI Documentation — Reference Model

The official Material UI docs are the single source of truth for all MUI usage.

**Important:** the llms.txt file is an **INDEX**, not documentation. Do NOT treat its link list as content. For every component or concept you use, fetch the specific `.md` page listed there.

Reference URLs:

- Index: https://mui.com/material-ui/llms.txt
- MCP guide: https://mui.com/material-ui/getting-started/mcp.md

When the MUI MCP server is available, use it. When not, fetch the `.md` URLs directly (they are plain markdown).

Do not rely solely on internal knowledge when implementing or customizing MUI components. Verify component APIs, props, styling approaches, and recommended patterns against the official docs.

---

## 18. MUI Code Generation Protocol (MANDATORY)

Before writing ANY MUI component code, execute these steps:

1. **IDENTIFY** the MUI components needed (e.g., TextField, Dialog, DataGrid, Select, Autocomplete).
2. **FETCH** the corresponding doc page from the index:
   `https://mui.com/material-ui/react-{component}.md`
   (e.g., `react-text-field.md`, `react-dialog.md`, `react-grid.md`).
3. **EXTRACT and APPLY:**
   - Current API props (not deprecated ones)
   - Recommended composition patterns
   - Slot-based customization (`slots` / `slotProps`) instead of `sx` overrides on internal elements
   - Controlled vs uncontrolled guidance
   - Accessibility requirements (labels, `aria-*`, focus management)
4. **VERIFY** against the deprecation page:
   `https://mui.com/material-ui/migration/migrating-from-deprecated-apis.md`
5. Only then write code.

If a doc page cannot be fetched, state this explicitly in the response and fall back to the closest documented pattern — never invent APIs.

**Rule:** if the generated code uses a prop, slot, or pattern that is not in the fetched doc, the code is wrong and must be revised.

---

## 19. MUI-Specific Coding Rules

### 19.1 Styling

- NEVER use inline `style={{}}` for anything theme-related (color, spacing, typography, radius).
- PREFER the `sx` prop for one-off styles.
- Use `styled()` or theme `components` overrides for reusable styling.
- NEVER target MUI internal class names (`.MuiInputBase-root`, `.MuiPaper-root`, etc.) in `sx` or `styled`. Use `slotProps` or theme overrides instead.
- Use theme tokens: `theme.spacing()`, `theme.palette.*`, `theme.typography.*`, `theme.shape.borderRadius`. Never hardcode px/hex values that exist as tokens.
- Use `theme.breakpoints` (via `sx` responsive object syntax or `useMediaQuery`) for responsiveness. Do not use raw `@media` in `sx`.

### 19.2 Component APIs

- Use `slotProps` / `slots` (MUI v6+) instead of deprecated `InputProps`, `inputProps`, `PaperProps`, `TransitionProps`, etc.
- Use `Grid` (v2) with `size={{ xs: 12, md: 6 }}` — NOT `GridLegacy` with `item xs={12}`.
- Use `TextField` with `slotProps={{ inputLabel: ... , htmlInput: ... }}` — NOT `InputLabelProps` / `inputProps`.
- Use `Dialog` with `slotProps={{ paper: ... }}` — NOT `PaperProps`.
- Use `Menu` / `Popover` with `slotProps` — NOT `PaperProps` / `TransitionProps`.
- For forms: use `Controller` from React Hook Form with MUI inputs; never manually wire `value`/`onChange` if RHF is in use.
- Use MUI's built-in `loading` prop on `Button` instead of custom spinners.
- Use `Autocomplete` for searchable selects; use `Select` for small fixed option sets.

### 19.3 Next.js App Router Integration

- Follow https://mui.com/material-ui/integrations/nextjs.md
- Use `@mui/material-nextjs/v15-appRouter` (or the version matching the installed MUI) with `AppRouterCacheProvider` in `app/providers.tsx`.
- Client components that use MUI interactive components MUST have `"use client"`.
- Theme provider and Emotion cache MUST be set up exactly as documented.
- Do not wrap server components in client providers unnecessarily.

### 19.4 RTL + Persian

- Follow https://mui.com/material-ui/customization/right-to-left.md
- Use `stylis-plugin-rtl` with `CacheProvider` and `prefixer`.
- Set `direction: 'rtl'` in theme.
- Use a Persian font (e.g., Vazirmatn) in the typography config.
- Verify layouts with RTL — do not assume LTR positioning.

### 19.5 Accessibility

- Every form input MUST have a label (visible or `aria-label`).
- Dialogs MUST have `aria-labelledby` / `aria-describedby`.
- Icons used as buttons MUST have `aria-label`.
- Use MUI's `focusVisible` and built-in focus management; do not override focus styles blindly.
- Use semantic MUI components (`Button`, `IconButton`, `Link`) rather than `div` with `onClick`.

### 19.6 Theme

- All theme customization lives in `src/theme/`.
- Use `createTheme` with `palette`, `typography`, `shape`, `spacing`, `breakpoints`, and `components` overrides.
- Do not scatter theme configuration across files.
- Prefer `components` overrides in the theme over per-component `sx` for repeated patterns.

---

## 20. MUI Architecture Review (additional checks)

In addition to Section 15, verify:

- [ ] No deprecated props (`InputProps`, `PaperProps`, `GridLegacy`, `TransitionProps`, etc.)
- [ ] No targeting of `.Mui*` internal classes in `sx` or `styled`
- [ ] Theme tokens used instead of hardcoded values
- [ ] `slotProps` / `slots` used for customization
- [ ] Grid v2 syntax (`size={{}}`, not `item xs={}`)
- [ ] `AppRouterCacheProvider` configured per official docs
- [ ] RTL provider + Persian typography configured
- [ ] MUI interactive components have `"use client"`
- [ ] No inline `style` for theme-related values
- [ ] Forms use `Controller` + RHF, not manual `value`/`onChange`
- [ ] Accessibility: labels, `aria-*`, focus management
- [ ] No invented MUI APIs — every prop verified against fetched docs

---

## 21. Using the MUI MCP Server

When the MUI MCP server is available, use it in this order:

1. For any component: call `get_component_docs` with the component name (e.g., `"TextField"`, `"Dialog"`).
2. For theming / customization: call `get_theme_docs` or fetch the relevant customization page.
3. For migrations: fetch `migrating-from-deprecated-apis.md` before writing any component that uses Props-based customization.
4. Always cite the fetched doc in a code comment if the pattern is non-obvious.

If MCP is unavailable, fetch the `.md` URLs directly from the index in `llms.txt`.

---

## 22. Common Component Doc URLs (fetch as needed)

| Component / Topic | Doc URL |
|---|---|
| TextField | https://mui.com/material-ui/react-text-field.md |
| Button | https://mui.com/material-ui/react-button.md |
| Dialog | https://mui.com/material-ui/react-dialog.md |
| Grid | https://mui.com/material-ui/react-grid.md |
| Select | https://mui.com/material-ui/react-select.md |
| Autocomplete | https://mui.com/material-ui/react-autocomplete.md |
| Card | https://mui.com/material-ui/react-card.md |
| Tabs | https://mui.com/material-ui/react-tabs.md |
| Snackbar | https://mui.com/material-ui/react-snackbar.md |
| Skeleton | https://mui.com/material-ui/react-skeleton.md |
| Theme | https://mui.com/material-ui/customization/theming.md |
| Themed components | https://mui.com/material-ui/customization/theme-components.md |
| Palette | https://mui.com/material-ui/customization/palette.md |
| Typography | https://mui.com/material-ui/customization/typography.md |
| Breakpoints | https://mui.com/material-ui/customization/breakpoints.md |
| Next.js integration | https://mui.com/material-ui/integrations/nextjs.md |
| RTL support | https://mui.com/material-ui/customization/right-to-left.md |
| Deprecated APIs | https://mui.com/material-ui/migration/migrating-from-deprecated-apis.md |
| Icons | https://mui.com/material-ui/icons.md |
| MCP | https://mui.com/material-ui/getting-started/mcp.md |

For components not listed here, look them up in the index:
https://mui.com/material-ui/llms.txt
