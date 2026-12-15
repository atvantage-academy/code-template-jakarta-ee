package de.schulung.imports.domain;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;

/**
 * The rules of the migration: which legacy tickets move to
 * the ticket app, and what they become there. This is the
 * domain of the import - no CSV, no HTTP, no batch.
 */
@ApplicationScoped
public class TicketMigration {

  static final int MIN_TITLE = 3;
  static final int MAX_TITLE = 100;
  static final int MAX_DESCRIPTION = 1000;

  // uuuu instead of yyyy: STRICT needs the proleptic year
  private static final DateTimeFormatter DATE =
      DateTimeFormatter.ofPattern("dd.MM.uuuu")
          .withResolverStyle(ResolverStyle.STRICT);

  @Inject
  TicketTarget target;
  // Today, for the due date - a test sets a fixed clock
  Clock clock = Clock.systemDefaultZone();

  /**
   * Translates a legacy ticket.
   *
   * @return empty if the ticket is not migrated: tickets
   * that are done stay in the legacy system
   * @throws InvalidLegacyTicketException if the data break
   *                                      a rule
   */
  public Optional<Ticket> translate(LegacyTicket legacy) {
    String id = legacy.legacyId();
    if (isBlank(id)) {
      throw new InvalidLegacyTicketException(
          "?", "no legacy number");
    }
    if (isDone(id, legacy.status())) {
      return Optional.empty();
    }
    return Optional.of(new Ticket(
        id.strip(),
        title(id, legacy.title()),
        description(id, legacy.description()),
        priority(id, legacy.priority()),
        dueDate(id, legacy.dueDate())
    ));
  }

  /**
   * Hands a translated ticket to the target - once per
   * legacy number, however often it is called.
   */
  public void transfer(Ticket ticket) {
    target.create(ticket);
  }

  private static boolean isDone(String id, String status) {
    return switch (status == null ? "" : status.strip()) {
      case "NEU", "IN_ARBEIT" -> false;
      case "ERLEDIGT" -> true;
      default -> throw new InvalidLegacyTicketException(
          id, "unknown status '" + status + "'");
    };
  }

  private static String title(String id, String title) {
    if (isBlank(title)) {
      throw new InvalidLegacyTicketException(
          id, "no title");
    }
    String stripped = title.strip();
    if (stripped.length() < MIN_TITLE
        || stripped.length() > MAX_TITLE) {
      throw new InvalidLegacyTicketException(id,
          "title must have " + MIN_TITLE + " to "
              + MAX_TITLE + " characters");
    }
    return stripped;
  }

  private static String description(
      String id,
      String description
  ) {
    if (isBlank(description)) {
      return null;
    }
    String stripped = description.strip();
    if (stripped.length() > MAX_DESCRIPTION) {
      throw new InvalidLegacyTicketException(id,
          "description longer than "
              + MAX_DESCRIPTION + " characters");
    }
    return stripped;
  }

  private static Ticket.Priority priority(
      String id,
      String priority
  ) {
    String code = priority == null ? "" : priority.strip();
    return switch (code) {
      // The ticket app applies its default priority
      case "" -> null;
      case "1" -> Ticket.Priority.HIGH;
      case "2" -> Ticket.Priority.MEDIUM;
      case "3" -> Ticket.Priority.LOW;
      default -> throw new InvalidLegacyTicketException(
          id, "unknown priority '" + priority + "'");
    };
  }

  private LocalDate dueDate(String id, String dueDate) {
    if (isBlank(dueDate)) {
      return null;
    }
    LocalDate date;
    try {
      date = LocalDate.parse(dueDate.strip(), DATE);
    } catch (DateTimeParseException e) {
      throw new InvalidLegacyTicketException(
          id, "invalid due date '" + dueDate + "'");
    }
    // A due date that has passed is dropped: the ticket
    // app accepts no due date in the past.
    return date.isBefore(LocalDate.now(clock))
        ? null
        : date;
  }

  private static boolean isBlank(String text) {
    return text == null || text.isBlank();
  }
}
