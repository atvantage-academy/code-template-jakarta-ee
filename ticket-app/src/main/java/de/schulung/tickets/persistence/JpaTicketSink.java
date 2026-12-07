package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketSink;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Stores the tickets with Jakarta Persistence. The domain does not know this class -
 * CDI injects it wherever a TicketSink is requested. @Typed limits the bean types to the
 * interface: nobody can inject JpaTicketSink directly and bypass the abstraction.
 */
@ApplicationScoped
@Typed(TicketSink.class)
public class JpaTicketSink implements TicketSink {

  @PersistenceContext(unitName = "ticketsUnit")
  EntityManager entityManager;

  @Override
  public Stream<Ticket> findAll() {
    return entityManager
        .createQuery("SELECT t FROM Ticket t ORDER BY t.createdAt", Ticket.class)
        .getResultList()
        .stream();
  }

  @Override
  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return entityManager
        .createQuery("SELECT t FROM Ticket t WHERE t.status = :status ORDER BY t.createdAt", Ticket.class)
        .setParameter("status", status)
        .getResultList()
        .stream();
  }

  @Override
  public Optional<Ticket> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(Ticket.class, id));
  }

  @Override
  public long count() {
    return entityManager
        .createQuery("SELECT COUNT(t) FROM Ticket t", Long.class)
        .getSingleResult();
  }

  @Override
  @Transactional
  public Ticket save(Ticket ticket) {
    entityManager.persist(ticket);
    return ticket;
  }
}
