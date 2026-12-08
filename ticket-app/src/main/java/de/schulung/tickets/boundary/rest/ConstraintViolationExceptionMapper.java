package de.schulung.tickets.boundary.rest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Comparator;
import java.util.List;

/**
 * Turns failed validation into 400 Bad Request with the invalid fields
 * and their messages.
 */
@Provider
public class ConstraintViolationExceptionMapper
    implements ExceptionMapper<ConstraintViolationException> {

  @Override
  public Response toResponse(ConstraintViolationException exception) {
    List<ValidationErrorDto.Violation> violations = exception
        .getConstraintViolations()
        .stream()
        .map(ConstraintViolationExceptionMapper::toViolation)
        .sorted(Comparator.comparing(ValidationErrorDto.Violation::field))
        .toList();
    return Response
        .status(Response.Status.BAD_REQUEST)
        .type(MediaType.APPLICATION_JSON)
        .entity(new ValidationErrorDto("Invalid ticket", violations))
        .build();
  }

  private static ValidationErrorDto.Violation toViolation(
      ConstraintViolation<?> violation
  ) {
    return new ValidationErrorDto.Violation(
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
