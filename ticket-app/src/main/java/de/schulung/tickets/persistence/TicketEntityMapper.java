package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Translates between the domain model and the entity. MapStruct generates the
 * implementation at compile time (target/generated-sources/annotations) - a CDI bean,
 * because of the component model.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface TicketEntityMapper {

  TicketEntity toEntity(Ticket ticket);

  Ticket toDomain(TicketEntity entity);
}
