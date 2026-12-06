package de.schulung.tickets.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

@Entity
@Table(name = "TICKET")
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
  private UUID id;
  @NotBlank
  @Size(min = 3, max = 100)
  private String title;
  @Size(max = 1000)
  private String description;
  @NotNull
  @Enumerated(EnumType.STRING)
  private Status status;
  @NotNull
  @Enumerated(EnumType.STRING)
  private Priority priority;
  @FutureOrPresent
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
