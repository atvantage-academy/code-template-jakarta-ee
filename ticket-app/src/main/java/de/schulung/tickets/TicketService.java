package de.schulung.tickets;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Manages the tickets. The CDI container creates exactly one instance for the whole
 * application (@ApplicationScoped) and hands it to everyone who asks for it with @Inject.
 */
@ApplicationScoped
public class TicketService {

  private final Map<UUID, Ticket> tickets = new ConcurrentHashMap<>();

  public Stream<Ticket> findAll() {
    return tickets.values().stream()
        .sorted(Comparator.comparing(Ticket::getCreatedAt));
  }

  public Stream<Ticket> findByStatus(Ticket.Status status) {
    return findAll()
        .filter(ticket -> ticket.getStatus() == status);
  }

  public Optional<Ticket> findById(UUID id) {
    return Optional.ofNullable(tickets.get(id));
  }

  // The container validates the parameter before the method runs (method validation):
  // an invalid ticket leads to a ConstraintViolationException.
  public Ticket create(@Valid @NotNull Ticket ticket) {
    ticket
        .setId(UUID.randomUUID())
        .setCreatedAt(LocalDateTime.now());
    tickets.put(ticket.getId(), ticket);
    return ticket;
  }
}
