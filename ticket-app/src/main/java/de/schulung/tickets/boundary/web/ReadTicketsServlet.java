package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * GET /tickets           - all tickets
 * GET /tickets?id=<id>   - the detail page of a ticket (404 if it does not exist)
 * GET /tickets?status=X  - tickets with this status (400 for an unknown status)
 */
@WebServlet("/tickets")
public class ReadTicketsServlet extends HttpServlet {

  @Inject
  TicketService ticketService;
  @Inject
  TicketEnumMapper mapper;

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String idParameter = request.getParameter("id");
    String statusParameter = request.getParameter("status");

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
      // A single ticket gets its own detail page.
      request.setAttribute("ticket", ticket.get());
      request
        .getRequestDispatcher("/WEB-INF/views/ticket.jsp")
        .forward(request, response);
      return;
    }

    List<Ticket> tickets;
    if (statusParameter != null) {
      Ticket.Status status;
      try {
        status = mapper.toStatus(statusParameter);
      } catch (IllegalArgumentException e) {
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid status: " + statusParameter);
        return;
      }
      tickets = ticketService.findByStatus(status).toList();
    } else {
      tickets = ticketService.findAll().toList();
    }

    // The servlet decides what to show, the JSP how to show it (Model 2).
    request.setAttribute("tickets", tickets);
    request.setAttribute("statuses", mapper.statuses());
    request.setAttribute("priorities", mapper.priorities());
    request
      .getRequestDispatcher("/WEB-INF/views/tickets.jsp")
      .forward(request, response);
  }
}
