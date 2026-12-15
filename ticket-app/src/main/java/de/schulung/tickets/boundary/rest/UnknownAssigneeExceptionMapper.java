package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.UnknownAssigneeException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * An unknown assignee is an invalid request: 400 with the field,
 * like a failed validation.
 */
@Provider
public class UnknownAssigneeExceptionMapper
    implements ExceptionMapper<UnknownAssigneeException> {

  @Override
  public Response toResponse(UnknownAssigneeException exception) {
    Response.Status status = Response.Status.BAD_REQUEST;
    Problem problem = new Problem(
        Problem.ABOUT_BLANK,
        status.getReasonPhrase(),
        status.getStatusCode(),
        "The ticket is invalid.",
        List.of(new Problem.Violation(
            "assignee",
            "unbekannter Benutzer"
        ))
    );
    return Response
        .status(status)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

}
