package de.schulung.tickets.boundary.rest;

import java.util.List;

/**
 * The answer to invalid input: one entry per invalid field. The frontend
 * shows the messages next to the fields.
 */
public record ValidationErrorDto(
    String title,
    List<Violation> violations
) {

  public record Violation(
      String field,
      String message
  ) {
  }

}
