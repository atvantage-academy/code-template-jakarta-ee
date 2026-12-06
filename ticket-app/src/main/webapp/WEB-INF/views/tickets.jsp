<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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
  <a href="tickets">Alle</a> ·
  <a href="tickets?status=OPEN">Offen</a> ·
  <a href="tickets?status=IN_PROGRESS">In Arbeit</a> ·
  <a href="tickets?status=DONE">Erledigt</a>
</nav>

<table>
  <thead>
  <tr><th>#</th><th>Titel</th><th>Status</th><th>Priorität</th><th>Fällig am</th><th></th></tr>
  </thead>
  <tbody>
  <c:forEach var="ticket" items="${tickets}">
    <tr>
      <td>${ticket.id}</td>
      <td><c:out value="${ticket.title}"/></td>
      <td>${ticket.status}</td>
      <td>${ticket.priority}</td>
      <td>${ticket.dueDate}</td>
      <td>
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
<c:if test="${not empty errors}">
  <ul class="errors">
    <c:forEach var="error" items="${errors}">
      <li><c:out value="${error}"/></li>
    </c:forEach>
  </ul>
</c:if>
<form action="create-ticket" method="post">
  <p>
    <label for="title">Titel</label><br>
    <input id="title" name="title" value="<c:out value="${form.title}"/>">
  </p>
  <p>
    <label for="description">Beschreibung</label><br>
    <textarea id="description" name="description" rows="4" cols="50"><c:out value="${form.description}"/></textarea>
  </p>
  <p>
    <label for="priority">Priorität</label><br>
    <select id="priority" name="priority">
      <option value="LOW">Niedrig</option>
      <option value="MEDIUM" selected>Mittel</option>
      <option value="HIGH">Hoch</option>
    </select>
  </p>
  <p>
    <label for="dueDate">Fällig am</label><br>
    <input id="dueDate" name="dueDate" type="date" value="${form.dueDate}">
  </p>
  <p>
    <button type="submit">Anlegen</button>
  </p>
</form>
</body>
</html>
