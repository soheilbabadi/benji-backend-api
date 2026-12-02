# Consultation Story 5 - Idempotent Payment Success Consumer

## Listener purpose and trigger

- `ConsultationPaymentSuccessListener` listens to `PaymentSucceededEvent`.
- Trigger annotation:
  `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)`.
- It only handles events where `serviceType == EXPERT_CONSULTATION`.

## Idempotency mechanism

- A new Mongo collection `consultation_processed_events` stores processed event markers.
- Entity: `ConsultationProcessedEvent`.
- Unique compound index on `(consultationPublicId, eventId)`.
- Before processing, listener checks:
  `existsByConsultationPublicIdAndEventId(publicId, eventId)`.

## Event id source

- `eventId` uses `PaymentSucceededEvent.transactionId` (string form).
- `PaymentSucceededEvent` documents `transactionId` as stable event/payment identity.

## Consultation state transition

- Lookup consultation by `publicId` from `serviceReferenceId`.
- If status is before submitted, move:
  `PAYMENT_PENDING -> SUBMITTED`.
- If already `SUBMITTED` or later lifecycle states
  (`UNDER_REVIEW`, `WAITING_FOR_USER`, `ANSWERED`, `CLOSED`), no regression occurs.

## ConsultationPayment projection update

- Projection source remains the event stream; no write path in create-payment service.
- Listener upserts `consultation_payments` by `consultationId = consultation publicId`.
- On success event:
  - `status = SUCCESS`
  - `providerPaymentId = gatewayReferenceId` (fallback: `transactionId`)
  - `amount = event.amount` when available
  - `updatedAt = now`
  - `paidAt = now` (event does not carry a payment timestamp field)

## Failure handling notes

- `PaymentOutboxDispatchService.dispatch(...)` publishes events in a `@Transactional` method and marks outbox rows as processed only after successful publish.
- `PaymentOutboxProcessor` retries failed dispatches via `markFailed(...)` and scheduled polling.
- `fallbackExecution = true` is retained to allow listener execution even if no transaction context is active for publication.
- Listener writes processed-event marker last. If a failure happens after consultation/projection updates but before marker write, retry remains safe because status/projection writes are idempotent and deduplication rechecks marker existence.

## Verification steps

1. Confirm consultation status transitions to `SUBMITTED` for successful consultation payments.
2. Confirm a marker row exists in `consultation_processed_events` for `(consultationPublicId, eventId)`.
3. Confirm `consultation_payments` projection contains `SUCCESS` status and payment identifiers.
