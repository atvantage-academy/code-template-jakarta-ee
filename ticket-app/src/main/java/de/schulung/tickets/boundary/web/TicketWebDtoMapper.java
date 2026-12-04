package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Translates the domain model into what the JSP shows. MapStruct generates the copying;
 * for status and priority it uses the label methods below (Ticket.Status -> String).
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TicketWebDtoMapper {

  TicketWebDto toDto(Ticket ticket);

  default String label(Ticket.Status status) {
    return switch (status) {
      case OPEN -> "Offen";
      case IN_PROGRESS -> "In Arbeit";
      case DONE -> "Erledigt";
    };
  }

  default String label(Ticket.Priority priority) {
    return switch (priority) {
      case LOW -> "Niedrig";
      case MEDIUM -> "Mittel";
      case HIGH -> "Hoch";
    };
  }
}
