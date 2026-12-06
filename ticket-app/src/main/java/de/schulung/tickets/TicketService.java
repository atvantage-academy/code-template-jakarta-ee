package de.schulung.tickets;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Manages the tickets - now in the database, through the EntityManager of Jakarta Persistence.
 */
@ApplicationScoped
public class TicketService {

  @PersistenceContext(unitName = "ticketsUnit")
  EntityManager entityManager;

  public Stream<Ticket> findAll() {
    return entityManager
        .createQuery("SELECT t FROM Ticket t ORDER BY t.createdAt", Ticket.class)
        .getResultList()
        .stream();
  }

  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return entityManager
        .createQuery("SELECT t FROM Ticket t WHERE t.status = :status ORDER BY t.createdAt", Ticket.class)
        .setParameter("status", status)
        .getResultList()
        .stream();
  }

  public Optional<Ticket> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(Ticket.class, id));
  }

  public long count() {
    return entityManager
        .createQuery("SELECT COUNT(t) FROM Ticket t", Long.class)
        .getSingleResult();
  }

  // The container validates the parameter before the method runs (method validation):
  // an invalid ticket leads to a ConstraintViolationException.
  // persist() needs a transaction - @Transactional starts one around the method.
  @Transactional
  public Ticket create(@Valid @NotNull Ticket ticket) {
    ticket.setCreatedAt(LocalDateTime.now());
    entityManager.persist(ticket);
    return ticket;
  }

  /**
   * Sets the ticket to DONE. Returns false if there is no ticket with this id.
   * The entity is managed inside the transaction - changing it is enough, no explicit save.
   */
  @Transactional
  public boolean close(UUID id) {
    Ticket ticket = entityManager.find(Ticket.class, id);
    if (ticket == null) {
      return false;
    }
    ticket.setStatus(Ticket.Status.DONE);
    return true;
  }
}
