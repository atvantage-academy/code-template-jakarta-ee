package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketSink;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Typed;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Implements the TicketSink of the domain with the Jakarta Data repository - the queries
 * are generated, only the mapping between entity and domain model remains here.
 * The domain does not notice the change: its interface stays the same.
 * <p>
 * {@code @PersistenceUnit} makes the persistence unit "ticketsUnit" known under the name the
 * repository uses as its data store. {@code @Typed} limits the bean types to the interface,
 * as with the JpaTicketSink before.
 */
@ApplicationScoped
@Typed(TicketSink.class)
@PersistenceUnit(name = "persistence/tickets", unitName = "ticketsUnit")
public class DataTicketSink implements TicketSink {

  @Inject
  TicketRepository repository;
  @Inject
  TicketEntityMapper mapper;

  @Override
  public Stream<Ticket> findAll() {
    return repository.findAllSorted().stream()
        .map(mapper::toDomain);
  }

  @Override
  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return repository.findByStatus(status).stream()
        .map(mapper::toDomain);
  }

  @Override
  public Optional<Ticket> findById(UUID id) {
    return repository.findById(id)
        .map(mapper::toDomain);
  }

  @Override
  public long count() {
    return repository.countAll();
  }

  @Override
  public Ticket save(Ticket ticket) {
    // insert returns the stored entity - with the id the database assigned
    return mapper.toDomain(repository.insert(mapper.toEntity(ticket)));
  }

  @Override
  public Ticket update(Ticket ticket) {
    return mapper.toDomain(repository.update(mapper.toEntity(ticket)));
  }

  @Override
  @Transactional
  public boolean deleteById(UUID id) {
    // deleteById of the repository does not tell whether there was a ticket with this id.
    Optional<TicketEntity> entity = repository.findById(id);
    entity.ifPresent(repository::delete);
    return entity.isPresent();
  }
}
