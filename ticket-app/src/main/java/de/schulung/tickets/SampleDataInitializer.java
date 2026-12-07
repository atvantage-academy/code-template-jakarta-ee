package de.schulung.tickets;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.inject.Inject;

import java.time.LocalDate;

/**
 * Creates a few tickets when the application starts. The TicketService only manages the
 * tickets - where sample data comes from is not its business.
 */
@ApplicationScoped
public class SampleDataInitializer {

  @Inject
  TicketService ticketService;

  void createSampleData(@Observes Startup event) {
    ticketService.create(new Ticket()
        .setTitle("Login schlägt mit Umlauten im Passwort fehl")
        .setDescription("Beim Passwort „Größe1!“ meldet der Login „ungültig“.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.HIGH)
        .setDueDate(LocalDate.now().plusDays(3)));
    ticketService.create(new Ticket()
        .setTitle("Export als CSV anbieten")
        .setDescription("Die Ticketliste soll sich als CSV herunterladen lassen.")
        .setStatus(Ticket.Status.OPEN)
        .setPriority(Ticket.Priority.MEDIUM));
    ticketService.create(new Ticket()
        .setTitle("Tippfehler auf der Startseite")
        .setDescription("„Tikcet“ statt „Ticket“.")
        .setStatus(Ticket.Status.DONE)
        .setPriority(Ticket.Priority.LOW));
  }
}
