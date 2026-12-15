package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketSink;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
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
  @Inject
  TicketEntityMapper mapper;

  @Override
  public Stream<Ticket> findAll() {
    return entityManager
        .createQuery("SELECT t FROM Ticket t ORDER BY t.createdAt", TicketEntity.class)
        .getResultList().stream()
        .map(mapper::toDomain);
  }

  @Override
  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return entityManager
        .createQuery("SELECT t FROM Ticket t WHERE t.status = :status ORDER BY t.createdAt", TicketEntity.class)
        .setParameter("status", status)
        .getResultList().stream()
        .map(mapper::toDomain);
  }

  @Override
  public Optional<Ticket> findById(UUID id) {
    return Optional.ofNullable(entityManager.find(TicketEntity.class, id))
        .map(mapper::toDomain);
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
    TicketEntity entity = mapper.toEntity(ticket);
    entityManager.persist(entity);
    // The database assigns the id - hand it back to the domain.
    return mapper.toDomain(entity);
  }

  @Override
  @Transactional
  public Ticket update(Ticket ticket) {
    // merge copies the state onto the managed entity with this id.
    TicketEntity entity = entityManager.merge(mapper.toEntity(ticket));
    return mapper.toDomain(entity);
  }

  @Override
  @Transactional
  public boolean deleteById(UUID id) {
    TicketEntity entity = entityManager.find(TicketEntity.class, id);
    if (entity == null) {
      return false;
    }
    entityManager.remove(entity);
    return true;
  }
}
