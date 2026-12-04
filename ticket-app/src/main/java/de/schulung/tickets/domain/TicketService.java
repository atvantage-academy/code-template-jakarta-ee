package de.schulung.tickets.domain;

import de.schulung.tickets.shared.interceptors.LogPerformance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * The business logic around tickets. It only knows the interface TicketSink, not how
 * tickets are stored - and gets it through the constructor, so a test can pass a mock.
 */
@ApplicationScoped
@LogPerformance
public class TicketService {

  private final TicketSink sink;

  @Inject
  public TicketService(TicketSink sink) {
    this.sink = sink;
  }

  // Only for the CDI container: for an @ApplicationScoped bean it creates a stand-in (proxy),
  // and that needs a constructor without parameters. The proxy is also where interceptors
  // like @LogPerformance come in.
  protected TicketService() {
    this(null);
  }

  public Stream<Ticket> findAll() {
    return sink.findAll();
  }

  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return sink.findByStatus(status);
  }

  public Optional<Ticket> findById(UUID id) {
    return sink.findById(id);
  }

  public long count() {
    return sink.count();
  }

  // The container validates the parameter before the method runs (method validation):
  // an invalid ticket leads to a ConstraintViolationException.
  public Ticket create(@Valid @NotNull Ticket ticket) {
    ticket.setCreatedAt(LocalDateTime.now());
    return sink.save(ticket);
  }

  /**
   * Sets the status of a ticket. Empty if there is no ticket with this id.
   */
  public Optional<Ticket> changeStatus(UUID id, @NotNull Ticket.Status status) {
    return sink.findById(id)
        .map(ticket -> {
          ticket.setStatus(status);
          return sink.update(ticket);
        });
  }
}
