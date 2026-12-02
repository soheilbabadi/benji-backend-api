# Consultation Story 6 - Outbox Integration Verification

## Consultation payment outbox flow

1. Payment success is written to PostgreSQL `payment_event_outbox`.
2. `PaymentOutboxProcessor` polls pending outbox rows on schedule.
3. `PaymentOutboxProcessor` calls `PaymentOutboxDispatchService.dispatch(eventId)`.
4. `PaymentOutboxDispatchService` deserializes payload and publishes `PaymentSucceededEvent` through `ApplicationEventPublisher`.
5. `ConsultationPaymentSuccessListener` consumes `PaymentSucceededEvent` and updates consultation state/projection.

## Why `@EventListener` is required

`ConsultationPaymentSuccessListener` uses `@EventListener` so listener exceptions propagate back to `ApplicationEventPublisher.publishEvent(...)`.

This is required for outbox retry behavior:

- If listener throws, `publishEvent(...)` throws.
- `PaymentOutboxDispatchService.dispatch(...)` fails before `markProcessed()`.
- `PaymentOutboxProcessor` catches the exception and calls `markFailed(...)`.

`@TransactionalEventListener(phase = AFTER_COMMIT)` was not suitable here because AFTER_COMMIT listener exceptions are not propagated to the publisher call path, which can allow outbox rows to be marked processed even when consultation-side processing failed.

## Failure recovery behavior

When listener processing fails:

1. `dispatch(...)` throws.
2. `PaymentOutboxProcessor` catches and calls `markFailed(eventId, exception)`.
3. `retryCount` increments and `lastError` is stored.
4. Event remains unprocessed and is retried in later polling cycles.
5. Retry timing is controlled by exponential backoff and max retry settings in outbox dispatch/processor.

## Idempotency behavior

Listener idempotency is enforced by:

- Existence check: `existsByConsultationPublicIdAndEventId(...)` before updates.
- Unique compound index on `consultation_processed_events` for `(consultationPublicId, eventId)`.

If processing is retried after a partial failure, duplicate side effects are prevented by this check plus unique index enforcement.

## Manual retry verification steps

1. Stop MongoDB (or make consultation Mongo writes fail).
2. Trigger a successful payment that emits `PAYMENT_SUCCEEDED` outbox row.
3. Observe outbox processor logs showing dispatch failure and `markFailed` retries.
4. Restore MongoDB.
5. Wait for next poll and observe successful dispatch/processing.
6. Confirm consultation status transitions to `SUBMITTED` and processed-event marker is present.
