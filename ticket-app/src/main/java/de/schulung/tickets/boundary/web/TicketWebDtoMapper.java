package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Translates the domain model into what the JSP shows. Only this direction is needed.
 * The labels are mapped deliberately, not taken from Enum#name(): renaming a constant must
 * not change the page.
 */
@ApplicationScoped
public class TicketWebDtoMapper {

  public TicketWebDto toDto(Ticket ticket) {
    return new TicketWebDto(
        ticket.getId(),
        ticket.getTitle(),
        ticket.getDescription(),
        label(ticket.getStatus()),
        label(ticket.getPriority()),
        ticket.getDueDate(),
        ticket.getCreatedAt()
    );
  }

  private static String label(Ticket.Status status) {
    return switch (status) {
      case OPEN -> "Offen";
      case IN_PROGRESS -> "In Arbeit";
      case DONE -> "Erledigt";
    };
  }

  private static String label(Ticket.Priority priority) {
    return switch (priority) {
      case LOW -> "Niedrig";
      case MEDIUM -> "Mittel";
      case HIGH -> "Hoch";
    };
  }
}
