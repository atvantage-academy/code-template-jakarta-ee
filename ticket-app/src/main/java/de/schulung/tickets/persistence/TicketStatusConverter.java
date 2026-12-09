package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Stores the status as a fixed code. The code stays the same
 * when a constant is renamed or the constants are reordered.
 */
@Converter(autoApply = true)
public class TicketStatusConverter
    implements AttributeConverter<Ticket.Status, String> {

  @Override
  public String convertToDatabaseColumn(Ticket.Status status) {
    if (status == null) {
      return null;
    }
    // No default: a new constant does not compile until
    // it has a code.
    return switch (status) {
      case OPEN -> "OPEN";
      case IN_PROGRESS -> "IN_PROGRESS";
      case DONE -> "DONE";
    };
  }

  @Override
  public Ticket.Status convertToEntityAttribute(String code) {
    if (code == null) {
      return null;
    }
    return switch (code) {
      case "OPEN" -> Ticket.Status.OPEN;
      case "IN_PROGRESS" -> Ticket.Status.IN_PROGRESS;
      case "DONE" -> Ticket.Status.DONE;
      default -> throw new IllegalArgumentException(
          "Unknown status code: " + code);
    };
  }
}
