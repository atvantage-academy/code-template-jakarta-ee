package de.schulung.tickets.boundary.rest;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * Answers 404 Not Found with a problem description instead of
 * an empty body.
 */
@Provider
public class NotFoundExceptionMapper
    implements ExceptionMapper<NotFoundException> {

  @Override
  public Response toResponse(NotFoundException exception) {
    Response.Status status = Response.Status.NOT_FOUND;
    Problem problem = new Problem(
        Problem.ABOUT_BLANK,
        status.getReasonPhrase(),
        status.getStatusCode(),
        "There is no ticket with this id.",
        List.of()
    );
    return Response
        .status(status)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

}
