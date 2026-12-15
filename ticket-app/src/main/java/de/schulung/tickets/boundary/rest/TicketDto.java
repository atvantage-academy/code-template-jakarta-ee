package de.schulung.tickets.boundary.rest;

import de.schulung.tickets.domain.Ticket;
import de.schulung.tickets.domain.validation.TicketTitle;
import de.schulung.tickets.shared.validation.MaximumFuture;
import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * A ticket of the REST API (schema Ticket in
 * vorlagen/openapi.yaml), for reading and for creating.
 * id, status and createdAt are read-only: the server sets
 * them. @JsonbTransient on the setter ignores them when
 * reading JSON - a client cannot send them - but still
 * writes them into the response. The constraints are
 * those of the domain model - reused, not repeated.
 */
public class TicketDto {

  private UUID id;
  @TicketTitle
  private String title;
  @Size(max = 1000)
  private String description;
  private Ticket.Status status;
  private Ticket.Priority priority;
  @FutureOrPresent
  @MaximumFuture(value = 1, unit = ChronoUnit.YEARS)
  private LocalDate dueDate;
  private LocalDateTime createdAt;
  @Size(max = 50)
  private String assignee;

  public UUID getId() {
    return id;
  }

  @JsonbTransient
  public void setId(UUID id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Ticket.Status getStatus() {
    return status;
  }

  @JsonbTransient
  public void setStatus(Ticket.Status status) {
    this.status = status;
  }

  public Ticket.Priority getPriority() {
    return priority;
  }

  public void setPriority(Ticket.Priority priority) {
    this.priority = priority;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public void setDueDate(LocalDate dueDate) {
    this.dueDate = dueDate;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  @JsonbTransient
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public String getAssignee() {
    return assignee;
  }

  public void setAssignee(String assignee) {
    this.assignee = assignee;
  }
}
