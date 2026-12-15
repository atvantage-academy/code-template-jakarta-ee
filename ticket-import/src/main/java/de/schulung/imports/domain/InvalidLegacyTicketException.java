package de.schulung.imports.domain;

/**
 * The data of a legacy ticket break a rule of the import:
 * the ticket cannot be translated. The job skips it
 * (skippable-exception-classes in legacy-import.xml).
 */
public class InvalidLegacyTicketException
    extends RuntimeException {

  public InvalidLegacyTicketException(
      String legacyId,
      String reason
  ) {
    super(legacyId + ": " + reason);
  }
}
