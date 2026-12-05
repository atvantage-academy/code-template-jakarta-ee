package de.schulung.tickets.boundary.rest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Comparator;
import java.util.List;

/**
 * Turns failed validation into 400 Bad Request with a problem description that names
 * each invalid field - the frontend shows the messages next to the fields.
 */
@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

  @Override
  public Response toResponse(ConstraintViolationException exception) {
    List<Problem.Violation> violations = exception.getConstraintViolations().stream()
        .map(violation -> new Problem.Violation(field(violation), violation.getMessage()))
        .sorted(Comparator.comparing(Problem.Violation::field))
        .toList();
    Problem problem = new Problem(
        "about:blank",
        "Invalid ticket",
        Response.Status.BAD_REQUEST.getStatusCode(),
        "The request contains invalid values.",
        violations
    );
    return Response.status(Response.Status.BAD_REQUEST)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

  // The path is e.g. "createTicket.ticket.title" - the last node is the field.
  private static String field(ConstraintViolation<?> violation) {
    String field = "";
    for (Path.Node node : violation.getPropertyPath()) {
      field = node.getName();
    }
    return field;
  }
}
