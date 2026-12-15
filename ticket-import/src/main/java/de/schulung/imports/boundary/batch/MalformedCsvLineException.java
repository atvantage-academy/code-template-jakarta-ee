package de.schulung.imports.boundary.batch;

/**
 * A line of the CSV file does not follow the format - it
 * is not even a legacy ticket. The job skips it
 * (skippable-exception-classes in legacy-import.xml).
 */
public class MalformedCsvLineException
    extends RuntimeException {

  public MalformedCsvLineException(
      long lineNumber,
      String reason
  ) {
    super("line " + lineNumber + ": " + reason);
  }
}
