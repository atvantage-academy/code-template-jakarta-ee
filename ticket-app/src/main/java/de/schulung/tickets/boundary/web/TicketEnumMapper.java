package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Translates status and priority between the domain and the values of request parameters
 * and form fields - in both directions. The values are mapped deliberately, not taken from
 * Enum#name(): renaming a constant must not change a link or a form.
 */
@ApplicationScoped
public class TicketEnumMapper {

  public String toValue(Ticket.Status status) {
    return switch (status) {
      case OPEN -> "OPEN";
      case IN_PROGRESS -> "IN_PROGRESS";
      case DONE -> "DONE";
    };
  }

  public Ticket.Status toStatus(String value) {
    return switch (value) {
      case "OPEN" -> Ticket.Status.OPEN;
      case "IN_PROGRESS" -> Ticket.Status.IN_PROGRESS;
      case "DONE" -> Ticket.Status.DONE;
      default -> throw new IllegalArgumentException("Invalid status: " + value);
    };
  }

  public String toValue(Ticket.Priority priority) {
    return switch (priority) {
      case LOW -> "LOW";
      case MEDIUM -> "MEDIUM";
      case HIGH -> "HIGH";
    };
  }

  public Ticket.Priority toPriority(String value) {
    return switch (value) {
      case "LOW" -> Ticket.Priority.LOW;
      case "MEDIUM" -> Ticket.Priority.MEDIUM;
      case "HIGH" -> Ticket.Priority.HIGH;
      default -> throw new IllegalArgumentException("Invalid priority: " + value);
    };
  }

  // The allowed values for links and select boxes (value -> constant), in the order of the enum.
  public Map<String, Ticket.Status> statuses() {
    return byValue(Ticket.Status.values(), this::toValue);
  }

  public Map<String, Ticket.Priority> priorities() {
    return byValue(Ticket.Priority.values(), this::toValue);
  }

  private static <E> Map<String, E> byValue(E[] constants, Function<E, String> toValue) {
    return Arrays.stream(constants)
        .collect(Collectors.toMap(toValue, Function.identity(), (a, b) -> a, LinkedHashMap::new));
  }
}
