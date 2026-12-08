package de.schulung.tickets.persistence;

import de.schulung.tickets.domain.Ticket;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Entity(name = "Ticket") // JPQL: SELECT t FROM Ticket t
@Table(name = "TICKETS") // table name in the database
public class TicketEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "ID")
  private UUID id;
  @Column(name = "TITLE")
  private String title;
  @Column(name = "DESCRIPTION", length = 1000)
  private String description;
  @Column(name = "STATUS")
  private Ticket.Status status;
  @Column(name = "PRIORITY")
  private Ticket.Priority priority;
  @Column(name = "DUE_DATE")
  private LocalDate dueDate;
  @Column(name = "CREATED_AT")
  private LocalDateTime createdAt;
  @Column(name = "ASSIGNEE")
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
