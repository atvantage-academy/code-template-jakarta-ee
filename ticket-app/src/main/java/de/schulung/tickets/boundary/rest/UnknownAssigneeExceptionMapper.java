package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.UnknownAssigneeException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * An unknown assignee is an invalid request: 400 with the field, like a failed validation.
 */
@Provider
public class UnknownAssigneeExceptionMapper implements ExceptionMapper<UnknownAssigneeException> {

  @Override
  public Response toResponse(UnknownAssigneeException exception) {
    Problem problem = new Problem(
        "about:blank",
        "Invalid ticket",
        Response.Status.BAD_REQUEST.getStatusCode(),
        exception.getMessage(),
        List.of(new Problem.Violation("assignee", "unbekannter Benutzer"))
    );
    return Response.status(Response.Status.BAD_REQUEST)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }
}
