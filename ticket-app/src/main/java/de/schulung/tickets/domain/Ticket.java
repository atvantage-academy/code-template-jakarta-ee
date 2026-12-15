package de.schulung.tickets.domain;

import de.schulung.tickets.domain.validation.TicketTitle;
import de.schulung.tickets.shared.validation.MaximumFuture;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
}
