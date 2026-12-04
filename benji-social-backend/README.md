# benji-backend-api
Benji started with one simple idea: keeping everything about our pets in one place.

## SeaweedFS object storage

The backend uses the SeaweedFS S3-compatible gateway through AWS SDK for Java.
The `ObjectStorage` interface remains the only storage port used by application modules.

Required environment variables:

- `OBJECT_STORAGE_ENDPOINT` - S3 gateway endpoint, for example `http://localhost:8333`
- `OBJECT_STORAGE_ACCESS_KEY` - gateway access key
- `OBJECT_STORAGE_SECRET_KEY` - gateway secret key
- `OBJECT_STORAGE_REGION` - signing region, default `us-east-1`
- `OBJECT_STORAGE_BUCKET_NAME` - bucket, default `benji-bucket`
- `OBJECT_STORAGE_PATH_STYLE_ACCESS_ENABLED` - usually `true` for SeaweedFS
- `OBJECT_STORAGE_CONNECTION_TIMEOUT` - default `10s`
- `OBJECT_STORAGE_REQUEST_TIMEOUT` - default `60s`
- `OBJECT_STORAGE_PRESIGN_EXPIRY_MINUTES` - default `5`

The local Compose stack creates a master, volume server, filer, and S3 gateway.
SeaweedFS credentials are supplied by:

- `SEAWEEDFS_ACCESS_KEY`
- `SEAWEEDFS_SECRET_KEY`
- Optional `OBJECT_STORAGE_BUCKET_NAME`

Example:

```bash
export SEAWEEDFS_ACCESS_KEY='local-access-key'
export SEAWEEDFS_SECRET_KEY='replace-for-your-local-environment'
docker compose -f benji-social-backend/docker-compose.yml up -d
```

The S3 gateway is exposed on host port `8333` for local use. Backend container traffic uses
`http://seaweedfs-s3:8333`. The backend creates the configured bucket automatically on first upload;
an existing bucket is preserved.

To verify locally, after the stack is healthy:

1. Start or confirm the PostgreSQL, Redis, MongoDB, and SeaweedFS services.
2. Start the backend with `OBJECT_STORAGE_ENDPOINT=http://localhost:8333`.
3. Authenticate and use an existing pet/avatar/album/lost-found/consultation upload endpoint.
4. Download through the API and verify the returned content type and bytes.
5. Verify authorization remains enforced by attempting downloads with an unauthorized user.

Production must use a dedicated SeaweedFS deployment, secret injection, TLS termination, restricted
network access, backup policies for master/filer/volume data, monitoring, and a tested recovery
procedure. Do not reuse local credentials or expose the gateway publicly unless explicitly secured.

## Migration from existing MinIO data

The repository configuration identifies an old MinIO deployment, but this checkout does not contain
evidence that it is reachable or that it holds live application data. No migration is performed.
Before cutover, inventory the old bucket and application database object keys, then copy with
AWS/S3-compatible tooling in read-only source mode:

1. Preserve bucket names and exact object keys.
2. Copy all objects with content types and relevant metadata.
3. Record source and destination object count, size, and SHA-256/S3 ETag where applicable.
4. Write a retry manifest containing source key, destination key, status, and error text.
5. Retry only failed manifest entries.
6. Compare every database-referenced key against destination objects.
7. Keep the original MinIO resources intact until application verification succeeds.

Do not run destructive source cleanup as part of migration.
