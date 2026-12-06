package de.schulung.tickets.boundary.rest;

import java.util.List;

/**
 * An error description in the format of RFC 9457 (Problem Details), schema Problem in
 * vorlagen/openapi.yaml.
 */
public record Problem(
    String type,
    String title,
    int status,
    String detail,
    List<Violation> violations
) {

  public static final String MEDIA_TYPE = "application/problem+json";

  public record Violation(String field, String message) {
  }
}
