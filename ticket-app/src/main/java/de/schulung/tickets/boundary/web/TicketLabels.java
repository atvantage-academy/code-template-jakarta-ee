package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;

/**
 * The labels the JSP shows for status and priority. The JSP imports the class
 * (page import) and calls the static methods in EL: ${TicketLabels.status(ticket.status)}.
 */
public final class TicketLabels {

  private TicketLabels() {
  }

  public static String status(Ticket.Status status) {
    return switch (status) {
      case OPEN -> "Offen";
      case IN_PROGRESS -> "In Arbeit";
      case DONE -> "Erledigt";
    };
  }

  public static String priority(Ticket.Priority priority) {
    return switch (priority) {
      case LOW -> "Niedrig";
      case MEDIUM -> "Mittel";
      case HIGH -> "Hoch";
    };
  }
}
