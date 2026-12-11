package de.schulung.tickets.domain;

/**
 * Something happened in the domain: a ticket was created. The domain only
 * announces it; who reacts, it does not know.
 */
public record TicketCreatedEvent(
    Ticket ticket
) {
}
