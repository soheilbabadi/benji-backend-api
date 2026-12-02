# Story 7 — Consultation MinIO attachment storage

## Identifier decision

ConsultationAttachment.consultationId stores the consultation publicId (UUID string), NOT the Mongo ObjectId. This matches the cross-store identifier strategy used by Payment (serviceReferenceId = publicId). Any future module that references an attachment must use the publicId and resolve the consultation via consultationRepository.findByPublicId().

## Upload flow

1. Client sends `multipart/form-data` to `POST /api/consultation-attachments` with:
   - `consultationId` (consultation `publicId`)
   - `file` (binary)
   - optional `description`
2. Backend resolves consultation by `publicId` and enforces participant access.
3. Backend validates file:
   - required and non-empty
   - max size: `10 MB`
   - allowed content types: `image/jpeg`, `image/png`, `image/webp`, `application/pdf`
   - magic-byte signature must match declared type
4. Backend builds object key:
   - `consultations/{consultationPublicId}/attachments/{uuid}.{ext}`
5. Backend uploads bytes through shared `ObjectStorage` to MinIO bucket from `app.minio.bucket-name`.
6. Backend saves Mongo metadata (`consultation_attachments`) with `storageKey` and `bucket`.

## Download flow (presigned URL)

1. Client calls `GET /api/consultation-attachments/{id}/download`.
2. Backend validates caller is consultation participant/admin.
3. Backend generates presigned URL via `ObjectStorage.presignedGetUrl(...)`.
4. Response returns:
   - `url`
   - `expiresInSeconds` (300)

The backend does not stream attachment bytes in this flow.

## Delete flow

1. Backend deletes Mongo attachment record.
2. Backend attempts MinIO object delete via `ObjectStorage.delete(bucket, key)`.
3. If MinIO delete fails, backend logs a warning and keeps request successful (orphan cleanup handled operationally).

## Validation rules

- Maximum file size: `10 * 1024 * 1024` bytes
- Allowed content types:
  - `image/jpeg`
  - `image/png`
  - `image/webp`
  - `application/pdf`
- Magic bytes checked for all allowed types.
- Original filename is sanitized before persistence.

## Object key convention

`consultations/{consultationPublicId}/attachments/{uuid}.{ext}`

No client filename is used in object keys.

## Failure handling

- **MinIO upload fails, Mongo not written:** upload exception propagates, no metadata row created.
- **Mongo save fails after MinIO upload:** backend attempts best-effort MinIO delete; cleanup failure is logged and original exception is rethrown.
- **Mongo delete succeeds, MinIO delete fails:** backend logs warning and returns success (orphan object possible).

## Configuration requirements

Attachment storage uses existing MinIO configuration (`app.minio.*`), populated from environment:

- `MINIO_ENDPOINT`
- `MINIO_ACCESS_KEY`
- `MINIO_SECRET_KEY`
- `MINIO_BUCKET_NAME`
- `MINIO_PRESIGN_EXPIRY_MINUTES`

## Frontend coordination

Attachment create endpoint changed from JSON body to `multipart/form-data`.
