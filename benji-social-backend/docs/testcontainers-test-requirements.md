# Testcontainers requirements for QA integration tests

The Story 1/2 Mongo integration tests use Testcontainers:

- `Story1MongoIndexIntegrationTest`
- `Story2PublicIdBackfillIntegrationTest`

They require a reachable Docker Engine.

## Required environment

- Docker daemon running
- Current user/session can access the Docker socket/endpoint
- Docker API compatibility with the Testcontainers runtime on the test classpath

## Expected behavior when Docker is unavailable

These two tests are annotated with:

`@Testcontainers(disabledWithoutDocker = true)`

When Docker is missing or not usable, JUnit/Testcontainers should skip these tests instead of failing the build.

## Typical command

```bash
./mvnw test
```

If running in restricted CI/container environments, ensure Docker is provided (for example via Docker socket mount or a Docker-in-Docker service) so the tests execute instead of being skipped.
