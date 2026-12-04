package de.schulung.tickets.boundary.web;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.TicketService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

/**
 * POST /create-ticket - creates a ticket from the form fields and redirects to the list
 * (Post/Redirect/Get), so that reloading the page does not submit the form again.
 * An invalid ticket is shown again in the form, together with the error messages.
 */
@WebServlet("/create-ticket")
public class CreateTicketServlet extends HttpServlet {

  @Inject
  TicketService ticketService;
  @Inject
  Validator validator;
  @Inject
  TicketWebDtoMapper mapper;

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");

    Ticket ticket = new Ticket();
    ticket.setTitle(request.getParameter("title"));
    ticket.setDescription(request.getParameter("description"));
    ticket.setStatus(Ticket.Status.OPEN);

    String priority = request.getParameter("priority");
    try {
      // Without a priority, the TicketService applies the configured default.
      ticket.setPriority(priority == null || priority.isBlank()
          ? null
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

    Set<ConstraintViolation<Ticket>> violations = validator.validate(ticket);
    if (!violations.isEmpty()) {
      List<String> errors = violations.stream()
          .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
          .sorted()
          .toList();
      response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
      request.setAttribute("errors", errors);
      request.setAttribute("form", ticket);
      request.setAttribute("tickets", ticketService.findAll().map(mapper::toDto).toList());
      request
        .getRequestDispatcher("/WEB-INF/views/tickets.jsp")
        .forward(request, response);
      return;
    }

    ticketService.create(ticket);
    response.sendRedirect(request.getContextPath() + "/tickets");
  }
}
