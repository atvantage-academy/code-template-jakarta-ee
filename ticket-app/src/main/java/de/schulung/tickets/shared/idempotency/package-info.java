/**
 * Idempotency as a cross-cutting concern: a method marked with
 * {@code @Idempotent} runs only once per key, a repetition gets
 * the recorded result. Like {@code shared.interceptors}, any
 * layer may use this package - and it uses no other layer of
 * the application. It knows neither HTTP nor tickets:
 * <ul>
 * <li>Where the key comes from, decides whoever receives a
 * request - it puts the key into the IdempotencyKeyHolder (the
 * REST boundary does so with a filter).</li>
 * <li>How a result is stored, decides an
 * IdempotentResultMapper for its type (the REST boundary brings
 * one for Response); otherwise JSON-B.</li>
 * <li>How the keys are stored, decides the implementation of
 * the port IdempotentExecution (JpaIdempotentExecution in
 * the persistence).</li>
 * </ul>
 * Where {@code @Idempotent} stands, is a decision: at a
 * resource method it is one of the API, at a domain service it
 * would be one of the business.
 */
package de.schulung.tickets.shared.idempotency;
