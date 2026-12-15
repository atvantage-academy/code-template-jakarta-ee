package de.schulung.tickets.boundary.rest.idempotency;

import de.schulung.tickets.boundary.rest.Problem;
import de.schulung.tickets.shared.idempotency.IdempotencyKeyException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * Answers a missing or misused Idempotency-Key with a problem
 * description (RFC 9457). The exception only knows its reason;
 * the status code is a decision of the API, so it is made here.
 */
@Provider
public class IdempotencyKeyExceptionMapper
    implements ExceptionMapper<IdempotencyKeyException> {

  @Override
  public Response toResponse(
      IdempotencyKeyException exception
  ) {
    int status = status(exception.getReason());
    Problem problem = new Problem(
        Problem.ABOUT_BLANK,
        title(exception.getReason()),
        status,
        exception.getMessage(),
        List.of()
    );
    return Response
        .status(status)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

  // With "about:blank", the title is the reason phrase of the
  // status code.
  private static String title(
      IdempotencyKeyException.Reason reason
  ) {
    return switch (reason) {
      case MISSING -> "Bad Request";
      case REUSED -> "Unprocessable Content";
      case IN_USE -> "Conflict";
    };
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
