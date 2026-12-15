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
 * Turns failed validation into 400 Bad Request with a problem
 * description (RFC 9457): one violation per invalid field.
 */
@Provider
public class ConstraintViolationExceptionMapper
    implements ExceptionMapper<ConstraintViolationException> {

  @Override
  public Response toResponse(
      ConstraintViolationException exception
  ) {
    List<Problem.Violation> violations = exception
        .getConstraintViolations()
        .stream()
        .map(ConstraintViolationExceptionMapper::toViolation)
        .sorted(Comparator.comparing(Problem.Violation::field))
        .toList();
    Response.Status status = Response.Status.BAD_REQUEST;
    Problem problem = new Problem(
        Problem.ABOUT_BLANK,
        status.getReasonPhrase(),
        status.getStatusCode(),
        "The ticket is invalid.",
        violations
    );
    return Response
        .status(status)
        .type(Problem.MEDIA_TYPE)
        .entity(problem)
        .build();
  }

  private static Problem.Violation toViolation(
      ConstraintViolation<?> violation
  ) {
    return new Problem.Violation(
        field(violation),
        violation.getMessage()
    );
  }

  // The path is e.g. "createTicket.ticket.title":
  // the last node is the field.
  private static String field(ConstraintViolation<?> violation) {
    String field = "";
    for (Path.Node node : violation.getPropertyPath()) {
      field = node.getName();
    }
    return field;
  }

}
