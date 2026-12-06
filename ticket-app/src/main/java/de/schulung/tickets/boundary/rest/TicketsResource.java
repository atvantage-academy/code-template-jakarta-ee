package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * The REST resource for tickets - a second boundary next to the servlets, using the same
 * TicketService. It implements the paths of vorlagen/openapi.yaml.
 */
@Path("tickets")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class TicketsResource {

  @Inject
  TicketService ticketService;
  @Inject
  TicketDtoMapper mapper;

  @GET
  public List<TicketDto> findTickets(@QueryParam("status") String status) {
    Stream<Ticket> tickets = status == null
        ? ticketService.findAll()
        : ticketService.findByStatus(parseStatus(status));
    return tickets
        .map(mapper::toDto)
        .toList();
  }

  @GET
  @Path("{id}")
  public TicketDto findTicketById(@PathParam("id") UUID id) {
    return ticketService.findById(id)
        .map(mapper::toDto)
        .orElseThrow(NotFoundException::new);
  }

  // A @QueryParam of type Ticket.Status would answer an unknown value with 404 -
  // that is what the specification says for query parameters. The API promises 400.
  private static Ticket.Status parseStatus(String status) {
    try {
      return Ticket.Status.valueOf(status);
    } catch (IllegalArgumentException e) {
      throw new BadRequestException("Unknown status: " + status);
    }
  }
}
