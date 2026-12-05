package de.schulung.tickets.domain;

import de.schulung.tickets.domain.validation.MaximumFuture;
import de.schulung.tickets.domain.validation.TicketTitle;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * The domain model of a ticket: the business rules (Bean Validation), no technology.
 */
public class Ticket {

  public enum Status {
    OPEN,
    IN_PROGRESS,
    DONE
  }

  public enum Priority {
    LOW,
    MEDIUM,
    HIGH
  }

  private UUID id;
  @TicketTitle
  private String title;
  @Size(max = 1000)
  private String description;
  @NotNull
  private Status status;
  // Without a priority, the TicketService applies the configured default.
  private Priority priority;
  @FutureOrPresent
  @MaximumFuture(value = 1, unit = ChronoUnit.YEARS)
  private LocalDate dueDate;
  private LocalDateTime createdAt;
  // The login of the person the ticket is assigned to - optional, checked against the user directory.
  @Size(max = 50)
  private String assignee;

  public UUID getId() {
    return id;
  }

  public Ticket setId(UUID id) {
    this.id = id;
    return this;
  }

  public String getTitle() {
    return title;
  }

  public Ticket setTitle(String title) {
    this.title = title;
    return this;
  }

  public String getDescription() {
    return description;
  }

  public Ticket setDescription(String description) {
    this.description = description;
    return this;
  }

  public Status getStatus() {
    return status;
  }

  public Ticket setStatus(Status status) {
    this.status = status;
    return this;
  }

  public Priority getPriority() {
    return priority;
  }

  public Ticket setPriority(Priority priority) {
    this.priority = priority;
    return this;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public Ticket setDueDate(LocalDate dueDate) {
    this.dueDate = dueDate;
    return this;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public Ticket setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
    return this;
  }

  public String getAssignee() {
    return assignee;
  }

  public Ticket setAssignee(String assignee) {
    this.assignee = assignee;
    return this;
  }
}
