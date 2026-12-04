package de.schulung.tickets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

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
  private String title;
  private String description;
  private Status status;
  private Priority priority;
  private LocalDate dueDate;
  private LocalDateTime createdAt;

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
}
