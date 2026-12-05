package de.schulung.tickets.domain;

import de.schulung.tickets.shared.interceptors.LogPerformance;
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
  private final UserDirectory userDirectory;
  private final Ticket.Priority defaultPriority;

  // The default priority comes from the configuration (MicroProfile Config), not from code.
  @Inject
  public TicketService(TicketSink sink,
                       UserDirectory userDirectory,
                       @ConfigProperty(name = "tickets.default-priority", defaultValue = "MEDIUM")
                       Ticket.Priority defaultPriority) {
    this.sink = sink;
    this.userDirectory = userDirectory;
    this.defaultPriority = defaultPriority;
  }

  // Only for the CDI container: for an @ApplicationScoped bean it creates a stand-in (proxy),
  // and that needs a constructor without parameters. The proxy is also where interceptors
  // like @LogPerformance come in.
  protected TicketService() {
    this(null, null, null);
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
    if (ticket.getAssignee() != null && !userDirectory.exists(ticket.getAssignee())) {
      throw new UnknownAssigneeException(ticket.getAssignee());
    }
    ticket.setCreatedAt(LocalDateTime.now());
    if (ticket.getPriority() == null) {
      ticket.setPriority(defaultPriority);
    }
    return sink.save(ticket);
  }
}
