package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Stores the priority as a fixed code, like the status.
 */
@Converter(autoApply = true)
public class TicketPriorityConverter
    implements AttributeConverter<Ticket.Priority, String> {

  @Override
  public String convertToDatabaseColumn(
      Ticket.Priority priority) {
    if (priority == null) {
      return null;
    }
    return switch (priority) {
      case LOW -> "LOW";
      case MEDIUM -> "MEDIUM";
      case HIGH -> "HIGH";
    };
  }

  @Override
  public Ticket.Priority convertToEntityAttribute(String code) {
    if (code == null) {
      return null;
    }
    return switch (code) {
      case "LOW" -> Ticket.Priority.LOW;
      case "MEDIUM" -> Ticket.Priority.MEDIUM;
      case "HIGH" -> Ticket.Priority.HIGH;
      default -> throw new IllegalArgumentException(
          "Unknown priority code: " + code);
    };
  }
}
