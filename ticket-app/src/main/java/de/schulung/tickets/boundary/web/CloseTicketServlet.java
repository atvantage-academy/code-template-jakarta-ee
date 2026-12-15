package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.TicketService;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.UUID;

/**
 * POST /close-ticket with the parameter id - sets the ticket to DONE and redirects to the list.
 */
@WebServlet("/close-ticket")
public class CloseTicketServlet extends HttpServlet {

  @Inject
  TicketService ticketService;

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    UUID id;
    try {
      id = UUID.fromString(request.getParameter("id"));
    } catch (IllegalArgumentException e) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
      return;
    }
    if (!ticketService.close(id)) {
      response.sendError(HttpServletResponse.SC_NOT_FOUND, "Ticket " + id + " not found");
      return;
    }
    response.sendRedirect(request.getContextPath() + "/tickets");
  }
}
