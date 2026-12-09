package de.schulung.tickets.boundary.rest;

import java.util.List;

/**
 * An error description in the format of RFC 9457 (Problem
 * Details). "violations" is an extension member of this API.
 */
public record Problem(
    String type,
    String title,
    int status,
    String detail,
    List<Violation> violations
) {

  public static final String MEDIA_TYPE =
      "application/problem+json";

  // "about:blank": the status code says it all,
  // the title is its reason phrase.
  public static final String ABOUT_BLANK = "about:blank";

  public record Violation(
      String field,
      String message
  ) {
  }

}
