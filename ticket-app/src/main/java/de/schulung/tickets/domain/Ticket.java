package de.schulung.tickets.domain;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The domain model of a ticket: the business rules (Bean Validation), no technology.
 */
@Getter
@Setter
@Accessors(chain = true)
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
  @NotBlank
  @Size(min = 3, max = 100)
  private String title;
  @Size(max = 1000)
  private String description;
  @NotNull
  private Status status;
  @NotNull
  private Priority priority;
  @FutureOrPresent
  private LocalDate dueDate;
  private LocalDateTime createdAt;
}
