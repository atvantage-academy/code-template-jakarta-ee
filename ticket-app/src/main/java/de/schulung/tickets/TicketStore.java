package de.schulung.tickets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Holds the tickets in memory - one instance for the whole application (singleton).
 * Pragmatic for a start; the module on CDI lets the container manage it.
 */
public final class TicketStore {

  private static final TicketStore INSTANCE = new TicketStore();

  private final Map<UUID, Ticket> tickets = new ConcurrentHashMap<>();

  private TicketStore() {
    add(new Ticket()
        .setTitle("Login schlägt mit Umlauten im Passwort fehl")
        .setDescription("Beim Passwort „Größe1!“ meldet der Login „ungültig“.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.HIGH)
        .setDueDate(LocalDate.now().plusDays(3)));
    add(new Ticket()
        .setTitle("Export als CSV anbieten")
        .setDescription("Die Ticketliste soll sich als CSV herunterladen lassen.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.MEDIUM));
    add(new Ticket()
        .setTitle("Tippfehler auf der Startseite")
        .setDescription("„Tikcet“ statt „Ticket“.")
        .setStatus(Ticket.Status.DONE)
        .setPriority(Ticket.Priority.LOW));
  }

  public static TicketStore getInstance() {
    return INSTANCE;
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

  public Ticket add(Ticket ticket) {
    ticket
        .setId(UUID.randomUUID())
        .setCreatedAt(LocalDateTime.now());
    tickets.put(ticket.getId(), ticket);
    return ticket;
  }
}
