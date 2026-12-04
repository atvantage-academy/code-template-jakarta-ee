package de.schulung.tickets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * POST /create-ticket - creates a ticket from the form fields and redirects to the list
 * (Post/Redirect/Get), so that reloading the page does not submit the form again.
 */
@WebServlet("/create-ticket")
public class CreateTicketServlet extends HttpServlet {

  private final TicketService ticketService = TicketService.getInstance();

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    request.setCharacterEncoding("UTF-8");
    String title = request.getParameter("title");
    if (title == null || title.isBlank()) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Title is required");
      return;
    }

    Ticket ticket = new Ticket();
    ticket.setTitle(title.strip());
    ticket.setDescription(request.getParameter("description"));
    ticket.setStatus(Ticket.Status.OPEN);

    String priority = request.getParameter("priority");
    try {
      ticket.setPriority(priority == null || priority.isBlank()
          ? Ticket.Priority.MEDIUM
          : Ticket.Priority.valueOf(priority));
    } catch (IllegalArgumentException e) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid priority: " + priority);
      return;
    }

    String dueDate = request.getParameter("dueDate");
    if (dueDate != null && !dueDate.isBlank()) {
      try {
        ticket.setDueDate(LocalDate.parse(dueDate));
      } catch (DateTimeParseException e) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid due date: " + dueDate);
        return;
      }
    }

    ticketService.create(ticket);
    response.sendRedirect(request.getContextPath() + "/tickets");
  }
}
