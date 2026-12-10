package de.schulung.tickets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.UUID;

/**
 * GET /tickets           - all tickets
 * GET /tickets?id=<id>   - a single ticket (404 if it does not exist)
 * GET /tickets?status=X  - tickets with this status (400 for an unknown status)
 */
@WebServlet("/tickets")
public class ReadTicketsServlet extends HttpServlet {

  private final TicketService ticketService = TicketService.getInstance();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
    String idParameter = request.getParameter("id");
    String statusParameter = request.getParameter("status");

    List<Ticket> tickets;
    if (idParameter != null) {
      UUID id;
      try {
        id = UUID.fromString(idParameter);
      } catch (IllegalArgumentException e) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id: " + idParameter);
        return;
      }
      var ticket = ticketService.findById(id);
      if (ticket.isEmpty()) {
        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Ticket " + id + " not found");
        return;
      }
      tickets = List.of(ticket.get());
    } else if (statusParameter != null) {
      Ticket.Status status;
      try {
        status = Ticket.Status.valueOf(statusParameter);
      } catch (IllegalArgumentException e) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid status: " + statusParameter);
        return;
      }
      tickets = ticketService.findByStatus(status).toList();
    } else {
      tickets = ticketService.findAll().toList();
    }

    response.setContentType("text/html");
    response.setCharacterEncoding("UTF-8");
    PrintWriter out = response.getWriter();
    out.println("<!doctype html>");
    out.println("<html lang=\"de\"><head><meta charset=\"utf-8\"><title>Tickets</title></head><body>");
    out.println("<h1>Tickets</h1>");
    out.println("<ul>");
    for (Ticket ticket : tickets) {
      out.println("<li>#<a href=\"/tickets?id=" + ticket.getId() + "\">" + ticket.getId() + "</a> "
          + ticket.getTitle()
          + " (" + ticket.getStatus() + ", " + ticket.getPriority() + ")</li>");
    }
    out.println("</ul>");
    out.println("</body></html>");
  }
}
