<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ page import="de.schulung.tickets.boundary.web.TicketLabels" %>
<!doctype html>
<html lang="de">
<head>
  <meta charset="utf-8">
  <title>Tickets</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles.css">
</head>
<body>
<h1>Tickets</h1>

<nav>
    Filter:
  <a href="tickets">Alle</a>
  <c:forEach var="status" items="${statuses}">
    · <a href="tickets?status=${status.key}">${TicketLabels.status(status.value)}</a>
  </c:forEach>
</nav>

<table>
  <thead>
  <tr><th>#</th><th>Titel</th><th>Status</th><th>Priorität</th><th>Fällig am</th><th></th></tr>
  </thead>
  <tbody>
  <c:forEach var="ticket" items="${tickets}">
    <tr>
      <td><a href="tickets?id=${ticket.id}">${ticket.id}</a></td>
      <td><a href="tickets?id=${ticket.id}"><c:out value="${ticket.title}"/></a></td>
      <td>${TicketLabels.status(ticket.status)}</td>
      <td>${TicketLabels.priority(ticket.priority)}</td>
      <td>${ticket.dueDate}</td>
      <td>
        <form action="delete-ticket" method="post">
          <input type="hidden" name="id" value="${ticket.id}">
          <button type="submit">Löschen</button>
        </form>
        <c:if test="${ticket.status != 'DONE'}">
          <form action="close-ticket" method="post">
            <input type="hidden" name="id" value="${ticket.id}">
            <button type="submit">Schließen</button>
          </form>
        </c:if>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty tickets}">
    <tr><td colspan="6">Keine Tickets gefunden.</td></tr>
  </c:if>
  </tbody>
</table>

<h2>Neues Ticket</h2>
<form action="create-ticket" method="post">
  <p>
    <label for="title">Titel</label><br>
    <input id="title" name="title" required>
  </p>
  <p>
    <label for="description">Beschreibung</label><br>
    <textarea id="description" name="description" rows="4" cols="50"></textarea>
  </p>
  <p>
    <label for="priority">Priorität</label><br>
    <select id="priority" name="priority">
      <option value="" selected>Standard</option>
      <c:forEach var="priority" items="${priorities}">
        <option value="${priority.key}">${TicketLabels.priority(priority.value)}</option>
      </c:forEach>
    </select>
  </p>
  <p>
    <label for="dueDate">Fällig am</label><br>
    <input id="dueDate" name="dueDate" type="date">
  </p>
  <p>
    <button type="submit">Anlegen</button>
  </p>
</form>
</body>
</html>
