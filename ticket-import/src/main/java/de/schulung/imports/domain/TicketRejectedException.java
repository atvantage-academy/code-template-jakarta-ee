package de.schulung.imports.domain;

/**
 * The target refuses the ticket - its data break a rule
 * there, or a ticket with the same legacy number was
 * created with different data before. Trying again will
 * not help.
 */
public class TicketRejectedException
    extends RuntimeException {

  public TicketRejectedException(
      String legacyId,
      String reason
  ) {
    super(legacyId + ": " + reason);
  }
}
