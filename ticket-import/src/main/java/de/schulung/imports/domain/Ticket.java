package de.schulung.imports.domain;

import java.time.LocalDate;

/**
 * A ticket as the import creates it in the ticket app. It
 * keeps the number of the legacy system: with it, the
 * import recognizes a ticket that it has already created.
 *
 * @param priority null: the ticket app applies its default
 * @param dueDate  null: no due date
 */
public record Ticket(
    String legacyId,
    String title,
    String description,
    Priority priority,
    LocalDate dueDate
) {

  public enum Priority {
    LOW,
    MEDIUM,
    HIGH
  }
}
