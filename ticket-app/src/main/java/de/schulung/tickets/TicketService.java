package de.schulung.tickets;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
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

  @PostConstruct
  void createSampleData() {
    create(new Ticket()
        .setTitle("Login schlägt mit Umlauten im Passwort fehl")
        .setDescription("Beim Passwort „Größe1!“ meldet der Login „ungültig“.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.HIGH)
        .setDueDate(LocalDate.now().plusDays(3)));
    create(new Ticket()
        .setTitle("Export als CSV anbieten")
        .setDescription("Die Ticketliste soll sich als CSV herunterladen lassen.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.MEDIUM));
    create(new Ticket()
        .setTitle("Tippfehler auf der Startseite")
        .setDescription("„Tikcet“ statt „Ticket“.")
        .setStatus(Ticket.Status.DONE)
        .setPriority(Ticket.Priority.LOW));
  }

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
