package de.schulung.tickets.domain;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * What the domain needs from a storage - without knowing how it is stored.
 * The domain defines this interface; the persistence layer implements it (dependency inversion).
 */
public interface TicketSink {

  Stream<Ticket> findAll();

  Stream<Ticket> findByStatus(Ticket.Status status);

  Optional<Ticket> findById(UUID id);

  long count();

  Ticket save(Ticket ticket);

  /**
   * Stores the changes to an existing ticket.
   */
  Ticket update(Ticket ticket);

  /**
   * Deletes the ticket. Returns false if there is no ticket with this id.
   */
  boolean deleteById(UUID id);
}
