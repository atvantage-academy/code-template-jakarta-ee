package de.schulung.tickets.domain;

import de.schulung.tickets.shared.interceptors.FireEvent;
import de.schulung.tickets.shared.interceptors.LogPerformance;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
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
 * tickets are stored - and gets it injected, so a test can pass a mock.
 */
@ApplicationScoped
@LogPerformance
public class TicketService {

  @Inject
  TicketSink sink;
  @Inject
  UserDirectory userDirectory;
  // The settings of the domain - such as the default
  // priority, which comes from the configuration, not from
  // code.
  @Inject
  DomainConfig config;

  public Stream<Ticket> findAll() {
    return sink.findAll();
  }

  // An own span inside the trace of the request - with the status as attribute.
  @WithSpan("find-tickets-by-status")
  public Stream<Ticket> findByStatus(@SpanAttribute("ticket.status") Ticket.Status status) {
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
  // The interceptor announces the new ticket: new TicketCreatedEvent(result).
  @FireEvent(TicketCreatedEvent.class)
  @WithSpan("create-ticket")
  public Ticket create(@Valid @NotNull Ticket ticket) {
    if (ticket.getAssignee() != null && !userDirectory.exists(ticket.getAssignee())) {
      throw new UnknownAssigneeException(ticket.getAssignee());
    }
    ticket.setCreatedAt(LocalDateTime.now());
    if (ticket.getPriority() == null) {
      ticket.setPriority(config.getDefaultPriority());
    }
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

  /**
   * Sets the ticket to DONE. Returns false if there is no ticket with this id.
   */
  public boolean close(UUID id) {
    return changeStatus(id, Ticket.Status.DONE).isPresent();
  }

  public boolean delete(UUID id) {
    return sink.deleteById(id);
  }
}
