<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="de.schulung.tickets.boundary.web.TicketLabels" %>
<!doctype html>
<html lang="de">
<head>
  <meta charset="utf-8">
  <title>Ticket #${ticket.id}</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles.css">
</head>
<body>
<p><a href="tickets">← Alle Tickets</a></p>

<h1>#${ticket.id} <c:out value="${ticket.title}"/></h1>

<dl>
  <dt>Status</dt>
  <dd>${TicketLabels.status(ticket.status)}</dd>
  <dt>Priorität</dt>
  <dd>${TicketLabels.priority(ticket.priority)}</dd>
  <dt>Fällig am</dt>
  <dd>${empty ticket.dueDate ? '–' : ticket.dueDate}</dd>
  <dt>Angelegt am</dt>
  <dd>${ticket.createdAt}</dd>
</dl>

<h2>Beschreibung</h2>
<p><c:out value="${empty ticket.description ? 'Keine Beschreibung.' : ticket.description}"/></p>
</body>
</html>
