package de.schulung.tickets.shared.idempotency;

import jakarta.enterprise.context.RequestScoped;
import lombok.Getter;
import lombok.Setter;

/**
 * The source of the idempotency key for the current call.
 * Whoever receives a request puts the key in here - the REST
 * boundary with the IdempotencyKeyFilter, a batch step or a
 * message listener would do so itself. The
 * IdempotencyInterceptor takes it from here, so it does not
 * need to know where it came from.
 * <p>
 * Request scoped: the container creates one holder per
 * request and throws it away afterwards. Everyone within one
 * request gets the same instance, and parallel requests never
 * see each other's keys - without a ThreadLocal of our own.
 * Outside an HTTP request, the request context is not active
 * by itself; the entry point then needs
 * {@code @ActivateRequestContext}.
 */
@Getter
@Setter
@RequestScoped
public class IdempotencyKeyHolder {

  // Use the generated getter and setter, not the field: callers
  // go through a CDI proxy, which forwards to the holder of
  // the current request.
  //
  // null: the call carries no key. The interceptor then
  // decides with @Idempotent(required) - error or no
  // idempotency.
  private String key;

}
