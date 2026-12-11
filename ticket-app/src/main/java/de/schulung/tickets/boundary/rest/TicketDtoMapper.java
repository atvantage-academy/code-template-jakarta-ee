package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Translates between the domain model and the DTO of the REST API.
 * MapStruct generates the implementation, a CDI bean.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TicketDtoMapper {

  TicketDto toDto(Ticket ticket);

  // A new ticket is always open; without a priority it gets MEDIUM.
  // id and createdAt are set by the service and the database.
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "status", constant = "OPEN")
  @Mapping(target = "priority", defaultValue = "MEDIUM")
  Ticket toDomain(TicketDto dto);

}
