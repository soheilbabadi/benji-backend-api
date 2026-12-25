---
name: benji-frontend-architecture
description: Enforces the architectural standards, separation of concerns, coding conventions, API integration, validation, and UI development rules for the Benji Social frontend. Use this skill whenever creating, modifying, reviewing, or refactoring frontend code.
---

# Benji Social Frontend Architecture

## 1. Project Technology Stack

The frontend application MUST use the following technologies:

- Next.js 16 with App Router
- TypeScript (strict mode)
- React
- Material UI (MUI)
- Emotion for MUI styling
- Axios for HTTP communication
- TanStack Query for server-state management
- React Hook Form for form management
- Zod for data validation
- MUI Icons
- ESLint

Do not introduce alternative libraries for these responsibilities without explicit approval.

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

These rules apply to the entire application without exceptions for individual features.

## 3. Mandatory Layer Separation

Every feature MUST separate the following responsibilities:

### 3.1 API Service Layer

Location:
`features/{feature}/api/`

Responsibilities:
- Communicate with backend APIs.
- Define HTTP requests.
- Handle request parameters and payloads.
- Return properly typed API responses.
- Use the shared Axios instance.
- Keep API endpoint definitions separate when appropriate.

Rules:
- Services MUST NOT contain UI logic.
- Services MUST NOT depend on React components.
- Services MUST NOT depend on Material UI.
- Services MUST NOT contain form validation logic.
- Services MUST NOT manage React state.
- Services MUST NOT display notifications or dialogs.
- Services MUST NOT access browser storage directly.
- Do not duplicate HTTP configuration across services.

Services must be reusable independently of the presentation layer.

### 3.2 Validation Layer

Location:
`features/{feature}/validation/`

Responsibilities:
- Define Zod schemas.
- Validate user input.
- Validate form data.
- Define reusable validation rules.
- Provide validation schemas for create and update operations.

Rules:
- Validation MUST be independent of API services.
- Validation MUST be independent of UI components.
- Do not implement validation rules directly inside components.
- Reuse common validation schemas where appropriate.
- Use Zod inference to derive types when appropriate.
- Do not duplicate validation rules across different components.

### 3.3 Types and DTO Layer

Location:
`features/{feature}/types/`

Responsibilities:
- Define backend request DTOs.
- Define backend response DTOs.
- Define domain-specific TypeScript types.
- Define UI-specific models when they differ from backend contracts.

Rules:
- Avoid using `any`.
- Prefer explicit interfaces and types.
- Do not mix API response models with presentation-specific models when their responsibilities differ.
- Do not invent backend fields or response structures.
- Follow actual backend API contracts.

### 3.4 Hooks Layer

Location:
`features/{feature}/hooks/`

Responsibilities:
- Integrate API services with TanStack Query.
- Define queries and mutations.
- Manage loading and error states.
- Handle cache invalidation.
- Define reusable feature-specific data hooks.

Rules:
- Components MUST NOT call Axios directly.
- Components MUST NOT call API service methods directly.
- API requests MUST be accessed through appropriate hooks.
- Query keys must be centralized and consistent.
- Use appropriate cache invalidation after mutations.
- Avoid duplicating query logic.

### 3.5 Presentation Layer

Location:
`features/{feature}/components/`

Responsibilities:
- Display information.
- Handle user interactions.
- Render forms and visual elements.
- Compose reusable UI components.

Rules:
- Use Material UI as the primary component library.
- Components MUST NOT contain direct HTTP requests.
- Components MUST NOT contain API endpoint definitions.
- Components MUST NOT implement business logic that belongs in services or hooks.
- Components MUST NOT contain inline Zod validation schemas.
- Reuse shared components whenever appropriate.
- Keep components focused and reasonably small.
- Separate reusable presentation components from feature-specific components.

### 3.6 Pages Layer

Location:
`features/{feature}/pages/`

Responsibilities:
- Compose feature components.
- Coordinate page-level interactions.
- Connect feature hooks to presentation components.

Rules:
- Pages MUST NOT implement API communication.
- Pages MUST NOT contain duplicated business logic.
- Pages MUST NOT become large monolithic components.
- Keep page composition simple.

## 4. Global Application Architecture

The following structure is the standard application structure:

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

## 5. API Communication Standards

All backend communication MUST follow a centralized HTTP architecture.

### Axios Configuration

Create one shared Axios instance.

Responsibilities:
- Configure API base URL through environment variables.
- Configure default headers.
- Handle authentication headers.
- Handle common HTTP errors.
- Configure request and response interceptors when necessary.
- Avoid duplicated configuration.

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

## 6. Form and Validation Standards

All forms MUST use:

- React Hook Form
- Zod
- The React Hook Form Zod resolver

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
- Rendering fields.
- Displaying validation messages.
- Handling user interactions.
- Submitting validated data through the appropriate feature hook.

Do not mix validation definitions, API communication, and UI rendering in one file.

## 7. State Management

Use the following rules:

- TanStack Query: Server state.
- React state: Local component state.
- React Hook Form: Form state.
- Context API: Shared application state only when appropriate.

Do not introduce Redux or another global state library without explicit approval.

Do not use TanStack Query as a replacement for local UI state.

## 8. Next.js and React Standards

- Use App Router.
- Prefer Server Components by default.
- Use Client Components only when browser APIs, React hooks, or client-side interactions are required.
- Add `"use client"` only where necessary.
- Avoid unnecessary client-side rendering.
- Keep server/client boundaries explicit.
- Avoid duplicating server and client responsibilities.
- Use proper loading and error boundaries.
- Use Next.js conventions for routing and layouts.

## 9. Material UI and Design Standards

Material UI MUST be the primary UI library.

Requirements:

- Use a centralized MUI theme.
- Support RTL.
- Support Persian language and typography.
- Support responsive layouts.
- Use reusable theme tokens.
- Maintain consistent spacing and typography.
- Use MUI components instead of creating unnecessary custom equivalents.
- Avoid arbitrary inline styling.
- Prefer theme-based styling and reusable styled components.
- Use MUI Icons consistently.

The application MUST be designed with mobile-first responsiveness.

## 10. Authentication and Security

- Follow the backend authentication contract.
- Use Bearer Token authentication where required.
- Centralize authentication header handling.
- Never hardcode credentials, tokens, or secrets.
- Use environment variables for configuration.
- Do not expose server-only secrets to client-side code.
- Handle unauthorized responses consistently.
- Do not assume that hiding a UI element replaces backend authorization.

## 11. Error Handling

Implement centralized error handling.

Requirements:
- Handle common HTTP errors centrally.
- Handle feature-specific errors at the appropriate layer.
- Keep user-facing messages separate from technical error details.
- Avoid exposing backend stack traces.
- Do not display notifications from API service methods.
- Provide consistent loading, success, and error feedback through the presentation layer.

## 12. Coding Standards

- TypeScript strict mode MUST remain enabled.
- Avoid `any`.
- Avoid unnecessary type assertions.
- Avoid duplicated code.
- Use meaningful names.
- Keep functions focused.
- Follow existing naming conventions.
- Prefer composition over inheritance.
- Do not introduce unnecessary abstractions.
- Do not create generic utilities without a real reuse requirement.
- Do not modify unrelated files.
- Do not silently change existing application behavior.

## 13. Backend Integration Rules

The backend is the source of truth for API contracts.

Before implementing a feature:

1. Inspect the existing backend API implementation.
2. Identify available endpoints.
3. Inspect request DTOs.
4. Inspect response DTOs.
5. Identify authentication requirements.
6. Identify validation and business rules.
7. Implement frontend integration based on actual contracts.

NEVER:
- Invent API endpoints.
- Assume response structures.
- Invent request properties.
- Replace backend business rules with frontend assumptions.
- Modify backend contracts without explicit authorization.

Frontend validation improves user experience but does not replace backend validation.

## 14. Development Workflow

Before implementing any feature:

1. Inspect the existing project structure.
2. Read and understand existing implementations.
3. Identify the affected feature modules.
4. Check whether reusable components or utilities already exist.
5. Follow the established architecture.
6. Implement each responsibility in its appropriate layer.
7. Avoid unnecessary dependencies.
8. Review all changes for architectural consistency.

When modifying existing features:
- Preserve existing functionality.
- Avoid unrelated refactoring.
- Maintain backward compatibility where required.
- Reuse existing implementations whenever appropriate.

## 15. Mandatory Architecture Review

Before considering any task complete, verify:

- [ ] API communication is isolated in service files.
- [ ] Validation schemas are isolated from UI components.
- [ ] DTOs and domain types are explicitly defined.
- [ ] TanStack Query hooks manage API interactions.
- [ ] Components do not call Axios or services directly.
- [ ] Presentation components do not contain business logic.
- [ ] Pages only compose and coordinate components.
- [ ] Shared HTTP configuration is centralized.
- [ ] Material UI conventions are followed.
- [ ] TypeScript strictness is preserved.
- [ ] No duplicated implementation has been introduced.
- [ ] Existing backend contracts have been respected.
- [ ] All architectural rules apply consistently across features.

If an implementation violates these rules, correct it before completing the task.

## 16. Final Instruction

Architectural consistency is mandatory across the entire Benji Social frontend.

No feature, page, component, service, or module is exempt from these rules.

Do not sacrifice separation of concerns for implementation speed.

When an existing implementation conflicts with these standards, identify the conflict and apply the smallest safe correction.

Do not introduce architectural changes outside the scope of the requested task without explicit approval.

The primary goal is a maintainable, modular, scalable, and type-safe frontend that can evolve alongside the Benji Social backend.
