# Story 8 - Append Consultation Answer to Pet Life Record

## Endpoint purpose

Owners can append selected parts of an answered consultation to the linked pet's pet life record.

`POST /api/consultations/{publicId}/append-to-pet-life-record`

## Authorization

- The caller must be authenticated.
- The caller must own the consultation.
- `ConsultationAuthorizationService.requireOwner(...)` enforces owner-only access.

## Request

`AppendConsultationToPetLifeRecordRequest` accepts:

- `includeAssessment` (boolean, default false)
- `includeRecommendedActions` (boolean, default false)
- `includeWarningSigns` (boolean, default false)
- `notes` (optional owner notes, maximum 1000 characters)

At least one selected section or non-blank owner note is required.

## Validation

- Consultation must exist.
- Consultation status must be `ANSWERED` or `CLOSED`.
- Consultation must have a non-null `petId`.
- Consultation must contain an expert answer.
- Pet and owner identifiers must be valid UUIDs for the Pet Life Record API.

## Mapping

The Pet Life Record entry uses:

- Event type: `VETERINARY_VISIT`
- Event date: current time
- Title: `Consultation result`
- Notes: selected answer sections joined by blank lines
- Metadata:
  - `source = "CONSULTATION"`
  - `sourceReferenceId = consultation.publicId`

Text mapping:

- `Assessment: <assessment>`
- `Recommended actions: <recommendedActions>`
- `Warning signs: <warningSigns>`
- `Owner notes: <notes>`

The answer's attachment list and urgency are not appended.

The ConsultationAnswer is read from the embedded `Consultation.answer` field. `ConsultationAnswerServiceImpl.create()` sets `consultation.answer` after saving the answer, so this is the exact stored representation used once a consultation is answered.

## Idempotency

The Consultation module uses `PetLifeRecordService.findByPetIdAndEventType(...)` for idempotency; it does not access the pet module repository directly. The service checks existing entries for the consultation pet and event type `VETERINARY_VISIT`. An entry is treated as the same consultation append when either:

- metadata contains the consultation publicId, or
- notes start with `Consultation result [<publicId>]`.

Existing entries are returned instead of creating duplicate entries.

PetLifeRecordEntry has a JSONB `metadata` field, and `PetLifeRecordService.create()` writes the supplied metadata map through `ObjectMapper` to that field. Therefore idempotency via `sourceReferenceId` works. The notes prefix remains a fallback for legacy or manually created records that do not contain the metadata.

## What is not included

- Consultation attachments
- Full consultation question or full answer text
- Urgency or in-person visit flags
- Any section that was not selected

## Frontend coordination

Frontend clients can call the new endpoint with the consultation publicId and a JSON request body.
