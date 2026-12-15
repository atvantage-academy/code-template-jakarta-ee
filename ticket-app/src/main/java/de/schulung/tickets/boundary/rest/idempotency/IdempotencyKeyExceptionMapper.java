package de.schulung.tickets.boundary.rest.idempotency;

import de.schulung.tickets.shared.idempotency.IdempotencyKeyException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Answers a missing or misused Idempotency-Key. The
 * exception only knows its reason; the status code is a
 * decision of the API, so it is made here.
 */
@Provider
public class IdempotencyKeyExceptionMapper
    implements ExceptionMapper<IdempotencyKeyException> {

  @Override
  public Response toResponse(
      IdempotencyKeyException exception
  ) {
    return Response
        .status(status(exception.getReason()))
        .type(MediaType.TEXT_PLAIN)
        .entity(exception.getMessage())
        .build();
  }

  // The status codes of the IETF draft "The Idempotency-Key
  // HTTP Header Field". As numbers: Response.Status has no
  // constant for 422 (fromStatusCode(422) is null).
  private static int status(
      IdempotencyKeyException.Reason reason
  ) {
    return switch (reason) {
      // The operation requires the header: Bad Request.
      case MISSING -> 400;
      // The key was used for a request with other data:
      // Unprocessable Content.
      case REUSED -> 422;
      // A request with the same key is in progress: Conflict.
      case IN_USE -> 409;
    };
  }

}
