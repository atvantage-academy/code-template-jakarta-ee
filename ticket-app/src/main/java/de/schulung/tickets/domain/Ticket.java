package de.schulung.tickets.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity(name = "Ticket") // JPQL: SELECT t FROM Ticket t
@Table(name = "TICKETS") // table name in the database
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

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "ID")
  private UUID id;
  @NotBlank
  @Size(min = 3, max = 100)
  @Column(name = "TITLE")
  private String title;
  @Size(max = 1000)
  @Column(name = "DESCRIPTION", length = 1000)
  private String description;
  @NotNull
  @Column(name = "STATUS")
  private Status status;
  @NotNull
  @Column(name = "PRIORITY")
  private Priority priority;
  @FutureOrPresent
  @Column(name = "DUE_DATE")
  private LocalDate dueDate;
  @Column(name = "CREATED_AT")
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
