package de.schulung.tickets.boundary.rest.idempotency;

import de.schulung.tickets.shared.idempotency.IdempotencyKeyHolder;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * Reads the header Idempotency-Key and puts it into the
 * IdempotencyKeyHolder - the REST boundary as the source of
 * the key. So the resource method does not need a parameter
 * for it, and the interceptor does not need the request.
 * <p>
 * Why a filter: Jakarta REST hands the request to its own
 * components (resources, filters, providers) - injecting it
 * into a CDI interceptor is not guaranteed before Jakarta
 * REST 5.0. The filter is the portable place to read a
 * header.
 */
// @Provider: Jakarta REST finds the filter by itself and
// runs it for every request of the API - like the
// ExceptionMappers. The filter only collects the key; whether
// it is used, decides @Idempotent at the resource method,
// through the IdempotencyInterceptor. Without it, the holder
// is filled and nobody reads it.
@Provider
public class IdempotencyKeyFilter
    implements ContainerRequestFilter {

  public static final String HEADER = "Idempotency-Key";

  // The filter exists once for the whole application, the
  // holder once per request. CDI injects a proxy that always
  // points to the holder of the current request.
  @Inject
  IdempotencyKeyHolder holder;

  // Runs for every request, after Jakarta REST has chosen
  // the resource method and before the method is called -
  // so before the IdempotencyInterceptor, which then finds
  // the key in the holder.
  @Override
  public void filter(ContainerRequestContext request) {
    // null if the header is missing - see the holder.
    holder.setKey(request.getHeaderString(HEADER));
  }

}
