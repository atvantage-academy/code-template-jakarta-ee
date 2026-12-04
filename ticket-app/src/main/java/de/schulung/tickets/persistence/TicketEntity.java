package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * How a ticket is stored: table and columns, no business rules.
 */
@Entity
@Table(name = "TICKET")
public class TicketEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;
  private String title;
  private String description;
  @Enumerated(EnumType.STRING)
  private Ticket.Status status;
  @Enumerated(EnumType.STRING)
  private Ticket.Priority priority;
  private LocalDate dueDate;
  private LocalDateTime createdAt;
  private String assignee;

  public UUID getId() {
    return id;
  }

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
