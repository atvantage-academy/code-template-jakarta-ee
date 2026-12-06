package de.schulung.tickets.domain;

import de.schulung.tickets.shared.interceptors.LogPerformance;
import io.opentelemetry.instrumentation.annotations.SpanAttribute;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.config.inject.ConfigProperty;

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
  private final Ticket.Priority defaultPriority;

  // The default priority comes from the configuration (MicroProfile Config), not from code.
  @Inject
  public TicketService(TicketSink sink,
                       @ConfigProperty(name = "tickets.default-priority", defaultValue = "MEDIUM")
                       Ticket.Priority defaultPriority) {
    this.sink = sink;
    this.defaultPriority = defaultPriority;
  }

  // Only for the CDI container: for an @ApplicationScoped bean it creates a stand-in (proxy),
  // and that needs a constructor without parameters. The proxy is also where interceptors
  // like @LogPerformance come in.
  protected TicketService() {
    this(null, null);
  }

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
  @WithSpan("create-ticket")
  public Ticket create(@Valid @NotNull Ticket ticket) {
    ticket.setCreatedAt(LocalDateTime.now());
    if (ticket.getPriority() == null) {
      ticket.setPriority(defaultPriority);
    }
    return sink.save(ticket);
  }
}
