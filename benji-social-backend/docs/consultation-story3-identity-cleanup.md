# Consultation Story 3 - Identity Parameters Cleanup

## Endpoints changed

1. `GET /api/consultations/owner/{ownerId}` removed  
   Replaced with `GET /api/consultations/owner/me`.

2. `GET /api/consultations/expert/{expertId}` removed  
   Replaced with `GET /api/consultations/expert/me`.

3. `GET /api/consultations/owner/{ownerId}/status/{status}` removed  
   Reuse `GET /api/consultations/status/{status}`.

4. `GET /api/expert-profiles/user/{userId}` removed  
   Replaced with `GET /api/expert-profiles/me`.

5. `GET /api/consultation-answers/expert/{expertId}` removed  
   Replaced with `GET /api/consultation-answers/me`.

6. `GET /api/consultation-attachments/uploader/{uploadedBy}` removed  
   Replaced with `GET /api/consultation-attachments/me`.

7. `GET /api/consultation-messages/consultation/{consultationId}/sender/{senderId}` removed  
   Replaced with `GET /api/consultation-messages/consultation/{consultationId}/me`.

## Authorization behavior

- Caller identity is no longer accepted as URL input for these endpoints.
- Services derive caller identity from `SecurityContextHolder` via `ConsultationAuthorizationService`.
- Existing participant/owner/expert/admin checks continue to apply in service layer.

## Expert profile admin update path

- `PUT /api/expert-profiles/{id}` remains owner/admin accessible for owner-editable fields (`bio`, `specialties`).
- `PUT /api/expert-profiles/{id}/admin` added for admin-scoped fields (`verificationStatus`, `isActive`), protected by `@PreAuthorize("hasRole('ADMIN')")`.
- `DELETE /api/expert-profiles/{id}` is now protected by `@PreAuthorize("hasRole('ADMIN')")`.

## Frontend coordination

Frontend clients must update calls from removed identity-parameter paths to the new `/me` endpoints.  
Calls to removed paths will fail after this change.
