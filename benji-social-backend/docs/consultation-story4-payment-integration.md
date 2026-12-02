# Consultation Story 4 - Payment Integration

## Flow (text diagram)

1. Client calls `POST /api/consultation-payments` with `consultationId` and optional `idempotencyKey`.
2. Consultation service resolves consultation by `publicId` first, then by Mongo `id` for compatibility.
3. Ownership is enforced through `ConsultationAuthorizationService.requireOwner(...)`.
4. Active tariff is loaded for `EXPERT_CONSULTATION`.
5. `PaymentApplicationService.createPayment(...)` is called.
6. On success, consultation snapshot fields are updated in Mongo:
   - `price` from tariff amount
   - `status` to `PAYMENT_PENDING`
7. Service returns payment bootstrap response (authority and gateway URL) to frontend.

## CreatePaymentRequest fields used

- `serviceType = PaidServiceType.EXPERT_CONSULTATION`
- `serviceReferenceId = UUID.fromString(consultation.publicId)`
- `idempotencyKey = request key or generated UUID`
- `userId` is passed as the authenticated caller UUID to `createPayment(...)`

## Tariff resolution logic

- Source: `TariffRepository.findByServiceTypeAndActiveTrue(PaidServiceType.EXPERT_CONSULTATION)`
- If missing, request fails with `NO_ACTIVE_TARIFF`.
- Tariff amount is copied into consultation `price` snapshot on successful payment bootstrap.
- `PaymentApplicationService.createPayment(...)` also resolves the active tariff internally in
  `PaymentWriteService.createTransaction(...)` before persisting `payment_transaction`.

## Idempotency key generation

- If request includes non-blank `idempotencyKey`, it is reused.
- Otherwise service generates `UUID.randomUUID().toString()`.
- The resulting key is passed to `PaymentApplicationService.createPayment(...)`.

## Error cases

- `NO_ACTIVE_TARIFF`: no active tariff exists for `EXPERT_CONSULTATION`.
- Payment service failure: exception propagates from `PaymentApplicationService`.
- Consultation status update failure: Mongo save failure propagates.

## Projection note

`consultation_payments` Mongo projection is no longer written in `create()`.  
Projection population is deferred to Story 5 event consumer flow.

## Create response fields

- `gatewayAuthority` and `gatewayUrl` are returned for frontend redirect.
- `providerPaymentId` is intentionally `null` at create time and is populated only after callback.

## Mapper note

`ConsultationPaymentMapper` ignores DTO-only fields `gatewayAuthority` and `gatewayUrl` because
the Mongo projection entity has no matching columns/properties for them.

## Frontend coordination

Create-payment response now includes payment bootstrap fields:
- `gatewayAuthority`
- `gatewayUrl`

Frontend should redirect using `gatewayUrl` (or fallback to authority-based handling).
