package de.schulung.tickets.boundary.rest;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * Answers 400 Bad Request with a problem description instead of
 * an empty body - for instance for an unknown status in the
 * query.
 */
@Provider
public class BadRequestExceptionMapper
    implements ExceptionMapper<BadRequestException> {

  @Override
  public Response toResponse(BadRequestException exception) {
    Response.Status status = Response.Status.BAD_REQUEST;
    Problem problem = new Problem(
        Problem.ABOUT_BLANK,
        status.getReasonPhrase(),
        status.getStatusCode(),
        exception.getMessage(),
        List.of()
    );
    return Response
        .status(status)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

}
