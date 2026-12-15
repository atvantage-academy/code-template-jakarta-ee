/**
 * The REST side of idempotency: the IdempotencyKeyFilter reads
 * the header Idempotency-Key for every request into the
 * IdempotencyKeyHolder, the ResponseResultMapper stores a
 * Response and rebuilds it, the IdempotencyKeyExceptionMapper
 * turns the reason of an IdempotencyKeyException into 400, 422
 * or 409. The mechanism itself - @Idempotent, the interceptor,
 * the port - lives in shared.idempotency and knows nothing of
 * Jakarta REST.
 */
package de.schulung.tickets.boundary.rest.idempotency;
